package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

public abstract class AbstractEntityGrapplingHook extends EntityProjectile implements MessageHookEntity.IHookingEntity {
   public Entity hookedEntity;
   public float grappleTimer;
   public float prevGrappleTimer;

   public AbstractEntityGrapplingHook(Level world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.renderDistanceWeight = 20.0;
   }

   public AbstractEntityGrapplingHook(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.ignoreFrustumCheck = true;
      this.renderDistanceWeight = 20.0;
   }

   public AbstractEntityGrapplingHook(Level world, LivingEntity shooter) {
      super(world, shooter);
      this.ignoreFrustumCheck = true;
      this.renderDistanceWeight = 20.0;
   }

   public void updateAll(Player player, HeroIteration iter, ItemStack heldItem) {
   }

   @Override
   public float getVelocityFactor() {
      return 4.0F;
   }

   @Override
   protected float getGravityVelocity() {
      return 0.02F;
   }

   @Override
   protected int getLifespan() {
      return 6000;
   }

   @Override
   public void hook(Entity entity) {
      this.hookedEntity = entity;
      this.inGround = false;
   }

   public Entity getAttachment() {
      return this.getShooter();
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.getShooter() != null) {
         if (this.getShooter().isEntityAlive()) {
            this.onUpdateInternal();
         } else {
            this.setDead();
         }
      }
   }

   public abstract void onUpdateInternal();

   public float getBrightness(float f) {
      int x = Mth.floor_double(this.posX);
      int y = Mth.floor_double(this.boundingBox.minY);
      int z = Mth.floor_double(this.posZ);
      if (this.getShooter() != null) {
         x = Mth.floor_double(this.getShooter().posX);
         y = Mth.floor_double(this.getShooter().boundingBox.minY);
         z = Mth.floor_double(this.getShooter().posZ);
      }

      return this.worldObj.blockExists(x, 0, z) ? this.worldObj.getLightBrightness(x, y, z) : 0.0F;
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.shootingEntity != null ? this.shootingEntity.getEntityId() : -1);
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.getEntityId() : -1);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      this.shootingEntity = this.worldObj.getEntityByID(buf.readInt());
      this.hookedEntity = this.worldObj.getEntityByID(buf.readInt());
   }
}
