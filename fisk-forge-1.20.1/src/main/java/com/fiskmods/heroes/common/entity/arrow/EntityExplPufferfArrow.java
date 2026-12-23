package com.fiskmods.heroes.common.entity.arrow;

import com.fiskmods.heroes.client.sound.SHSounds;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.level.Level;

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
         if (!this.worldObj.isRemote) {
            this.worldObj.createExplosion(this.getShooter(), this.posX, this.posY, this.posZ, 1.5F, false);
            this.setDead();
         }
      } else if (this.ticksInGround > 1) {
         this.worldObj.spawnParticle("smoke", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
      }
   }

   @Override
   public void readEntityFromNBT(CompoundTag compound) {
      super.readEntityFromNBT(compound);
      if (compound.hasKey("Fuse", 99)) {
         this.fuse = compound.getShort("Fuse");
      }
   }

   @Override
   public void writeEntityToNBT(CompoundTag compound) {
      super.writeEntityToNBT(compound);
      compound.setShort("Fuse", (short)this.fuse);
   }

   @Override
   public void onCollideWithPlayer(Player player) {
      if (player == this.getShooter()) {
         super.onCollideWithPlayer(player);
      }
   }
}
