package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public class EntityExplPufferfArrow extends EntityPufferfishArrow {
   private int fuse = 30;

   public EntityExplPufferfArrow(Level world) {
      super(world);
   }

   public EntityExplPufferfArrow(Level world, double x, double y, double z) {
      super(world, x, y, z);
   }

   public EntityExplPufferfArrow(Level world, LivingEntity shooter, float velocity) {
      super(world, shooter, velocity);
   }

   public EntityExplPufferfArrow(Level world, LivingEntity shooter, float velocity, boolean horizontal) {
      super(world, shooter, velocity, horizontal);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.update();
   }

   @Override
   public void inEntityUpdate(LivingEntity living) {
      super.inEntityUpdate(living);
      this.update();
   }

   protected void update() {
      if (this.ticksInGround == 1) {
         this.playSound(SHSounds.ENTITY_ARROW_PUFFERFISH_PRIMED.toString(), 1.0F, 1.0F);
      } else if (this.ticksInGround > this.fuse) {
         if (!this.level.isClientSide) {
            this.level.explode(this.getShooter(), this.getX(), this.getY(), this.getZ(), 1.5F, false);
            this.discard();
         }
      } else if (this.ticksInGround > 1) {
         this.level.spawnParticle("smoke", this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Fuse", 99)) {
         this.fuse = compound.getShort("Fuse");
      }
   }

   @Override
   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putShort("Fuse", (short)this.fuse);
   }

   @Override
   public void onCollideWithPlayer(Player player) {
      if (player == this.getShooter()) {
         super.onCollideWithPlayer(player);
      }
   }
}
