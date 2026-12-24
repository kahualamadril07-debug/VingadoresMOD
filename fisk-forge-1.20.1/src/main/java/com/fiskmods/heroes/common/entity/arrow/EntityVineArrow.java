package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.entity.EntityGrappleRope;
import com.fiskmods.heroes.common.network.MessageGrappleArrowCut;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

public class EntityVineArrow extends EntityGrappleArrow {
   public EntityVineArrow(Level world) {
      super(world);
   }

   public EntityVineArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityVineArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityVineArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.update();
      if (this.getIsSnake()) {
         for (Entity entity : this.level.getEntities(this, this.getBoundingBox())) {
            if (entity instanceof LivingEntity) {
               AABB aabb = entity.getBoundingBox().copy();
               aabb.maxY = aabb.minY + this.height;
               if (aabb.intersectsWith(this.getBoundingBox())) {
                  entity.hurt(ModDamageSources.SNAKE, Rule.DMG_SNAKE.get());
               }
            }
         }
      }
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      if (!this.getIsSnake()) {
         super.inEntityUpdate(living);
         boolean prev = this.getIsCableCut();
         this.update();
         if (this.getIsCableCut() && !prev) {
            SHNetworkManager.wrapper.sendToDimension(new MessageGrappleArrowCut(living, this), living.dimension);
         }
      } else {
         this.tickCount++;
         if (++this.ticksInGround == 1200) {
            this.discard();
         }
      }
   }

   protected void update() {
      if (!this.level.isClientSide
         && this.ticksInGround > 0
         && !this.getIsSnake()
         && !this.getIsCableCut()
         && this.random.nextInt(Math.max(100 - this.ticksInGround, 10)) == 0) {
         this.setIsCableCut(true);
         this.level.playSound(this.getShooter(), SHSounds.ENTITY_ARROW_VINE_SNAP.toString(), 1.0F, 0.8F);
      }
   }

   @Override
   public EntityGrappleRope makeCable(LivingEntity living, Player player) {
      return super.makeCable(living, player).setColor(3558691, 2702363);
   }

   @Override
   public void readAdditionalSaveData(CompoundTag nbt) {
      super.readAdditionalSaveData(nbt);
      this.setIsSnake(nbt.getBoolean("Snake"));
   }

   @Override
   public void addAdditionalSaveData(CompoundTag nbt) {
      super.addAdditionalSaveData(nbt);
      nbt.putBoolean("Snake", this.getIsSnake());
   }

   @Override
   protected void defineSynchedData() {
      super.defineSynchedData();
      this.entityData.addObject(20, (byte)0);
   }

   public boolean getIsSnake() {
      return this.entityData.getWatchableObjectByte(20) > 0;
   }

   public void setIsSnake(boolean flag) {
      this.entityData.updateObject(20, (byte)(flag ? 1 : 0));
   }
}
