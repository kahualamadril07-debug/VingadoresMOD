package com.fiskmods.heroes.common.entity;

import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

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
      this.setSize(0.1F, 0.1F);
   }

   public EntityGrappleRope(Level world, LivingEntity entity, Player player) {
      this(world);
      this.entity = entity;
      this.player = player;
      this.setLocationAndAngles(
         entity.posX, entity.posY + entity.height / 2.0F, entity.posZ, entity.rotationYaw, entity.rotationPitch
      );
   }

   public EntityGrappleRope setColor(int primary, int secondary) {
      this.primaryColor = primary;
      this.secondaryColor = secondary;
      return this;
   }

   public void onUpdate() {
      if (this.ticksExisted > 1) {
         this.setDead();
      }
   }

   public void readEntityFromNBT(CompoundTag nbt) {
   }

   public void writeEntityToNBT(CompoundTag nbt) {
   }

   protected void entityInit() {
   }
}
