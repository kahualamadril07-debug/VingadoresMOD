package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.ProjectileRay;
import com.fiskmods.heroes.common.projectile.ProjectileRenderType;
import com.fiskmods.heroes.common.projectile.ProjectileSimulator;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehavior;
import com.fiskmods.heroes.common.projectile.behavior.ProjectileBehaviorBullet;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class Bullet {
   public int hash;

   public Bullet() {
      this(0);
   }

   public Bullet(int hashCode) {
      this.hash = hashCode;
   }

   public ItemStack create(int stackSize) {
      return new ItemStack(ModItems.bullet, stackSize, this.hash);
   }

   public ItemStack create() {
      return this.create(1);
   }

   public Bullet copy() {
      return new Bullet(this.hash);
   }

   public Bullet strip() {
      this.hash = new Bullet(0).set(this.getPropellant()).set(this.getCasing()).hash;
      return this;
   }

   public BulletPropellant getPropellant() {
      return BulletPropellant.get(this.hash & 31);
   }

   public BulletCasing getCasing() {
      return BulletCasing.get(this.hash >> 5 & 31);
   }

   public BulletTip getTip() {
      return BulletTip.get(this.hash >> 10 & 31);
   }

   public List<BulletComponentRegistry.BulletComponent<?>> getComponents() {
      return Arrays.asList(this.getTip(), this.getCasing(), this.getPropellant());
   }

   public Bullet set(BulletPropellant propellant) {
      this.hash = this.hash & -32 | BulletPropellant.getId(propellant);
      return this;
   }

   public Bullet set(BulletCasing casing) {
      this.hash = this.hash & -993 | BulletCasing.getId(casing) << 5;
      return this;
   }

   public Bullet set(BulletTip tip) {
      this.hash = this.hash & -31745 | BulletTip.getId(tip) << 10;
      return this;
   }

   public void shoot(Level world, ProjectileRay ray, BiFunction<Entity, Hero, Float> damage, byte[] data) {
      ProjectileBehavior behavior = new ProjectileBehaviorBullet(damage, this);
      ProjectileSimulator.get(world).add(ray.setPiercing(this.getTip().canPierceMultiple(this)), behavior, ProjectileRenderType.BULLET_GUN, data);
   }

   public float getDamage() {
      BulletTip tip = this.getTip();
      return tip.calculateDamage(this, tip.damage * this.getCasing().damage * this.getPropellant().damage);
   }

   public float getRange() {
      return this.getPropellant().range * this.getCasing().range;
   }

   public float getAccuracy() {
      return this.getTip().calculateAccuracy(this, this.getCasing().accuracy);
   }

   public float getSpeed() {
      return this.getTip().calculateSpeed(this, this.getPropellant().speed);
   }

   @Override
   public int hashCode() {
      return this.hash;
   }

   @Override
   public boolean equals(Object obj) {
      return obj instanceof Bullet && this.hash == ((Bullet)obj).hash;
   }

   public static Bullet get(ItemStack stack) {
      return new Bullet(stack.getDamageValue());
   }

   public static Bullet fromCrafting(Container inventory) {
      BulletTip tip = BulletTip.REGISTRY.fromStack(inventory.getStackInSlot(0));
      BulletCasing casing = BulletCasing.REGISTRY.fromStack(inventory.getStackInSlot(1));
      BulletPropellant propellant = BulletPropellant.REGISTRY.fromStack(inventory.getStackInSlot(2));
      return tip != null && casing != null && propellant != null ? new Bullet().set(tip).set(casing).set(propellant) : null;
   }

   public static ItemStack create(Bullet bullet, int stackSize) {
      return bullet != null ? bullet.create(stackSize) : null;
   }
}
