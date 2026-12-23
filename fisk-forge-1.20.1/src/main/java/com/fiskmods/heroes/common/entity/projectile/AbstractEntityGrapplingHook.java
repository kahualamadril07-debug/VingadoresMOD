package com.fiskmods.heroes.common.entity.projectile;

import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.network.MessageHookEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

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
   public void tick() {
      super.tick();
      this.prevGrappleTimer = this.grappleTimer;
      if (this.getShooter() != null) {
         if (this.getShooter().isAlive()) {
            this.onUpdateInternal();
         } else {
            this.discard();
         }
      }
   }

   public abstract void onUpdateInternal();

   public float getBrightness(float f) {
      int x = Mth.floor(this.posX);
      int y = Mth.floor(this.boundingBox.minY);
      int z = Mth.floor(this.posZ);
      if (this.getShooter() != null) {
         x = Mth.floor(this.getShooter().posX);
         y = Mth.floor(this.getShooter().boundingBox.minY);
         z = Mth.floor(this.getShooter().posZ);
      }

      return this.level.hasChunkAt(x, 0, z) ? this.level.getLightBrightness(x, y, z) : 0.0F;
   }

   @Override
   public void writeSpawnData(ByteBuf buf) {
      buf.writeInt(this.shootingEntity != null ? this.shootingEntity.getId() : -1);
      buf.writeInt(this.hookedEntity != null ? this.hookedEntity.getId() : -1);
   }

   @Override
   public void readSpawnData(ByteBuf buf) {
      this.shootingEntity = this.level.getEntityByID(buf.readInt());
      this.hookedEntity = this.level.getEntityByID(buf.readInt());
   }
}
