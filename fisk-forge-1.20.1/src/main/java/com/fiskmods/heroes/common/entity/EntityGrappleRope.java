package com.fiskmods.heroes.common.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class EntityGrappleRope extends Entity {
   public LivingEntity entity;
   public Player player;
   public int primaryColor = 8349260;
   public int secondaryColor = 5916470;

   public EntityGrappleRope(Level world) {
      super(world);
      this.noClip = true;
      this.renderDistanceWeight = 10.0;
      this.ignoreFrustumCheck = true;
      this.preventEntitySpawning = false;
      this.refreshDimensions(0.1F, 0.1F);
   }

   public EntityGrappleRope(Level world, LivingEntity entity, Player player) {
      this(world);
      this.entity = entity;
      this.player = player;
      this.moveTo(
         entity.getX(), entity.getY() + entity.height / 2.0F, entity.getZ(), entity.yRot, entity.xRot
      );
   }

   public EntityGrappleRope setColor(int primary, int secondary) {
      this.primaryColor = primary;
      this.secondaryColor = secondary;
      return this;
   }

   public void onUpdate() {
      if (this.tickCount > 1) {
         this.discard();
      }
   }

   public void readAdditionalSaveData(CompoundTag nbt) {
   }

   public void addAdditionalSaveData(CompoundTag nbt) {
   }

   protected void defineSynchedData() {
   }
}
