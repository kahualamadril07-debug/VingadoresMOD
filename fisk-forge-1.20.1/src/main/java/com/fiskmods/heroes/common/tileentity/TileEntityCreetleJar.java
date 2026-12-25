package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;

public class TileEntityCreetleJar extends TileEntitySH {
   public static final int MAX_FOOD = 8;
   private EntityCreetle creetle;
   private String customName;
   private int foodLevel;
   private int power;

   public TileEntityCreetleJar() {
   }

   public void updateEntity() {
      if (this.creetle != null) {
         this.creetle.prevLimbSwingAmount = this.creetle.limbSwingAmount;
         double d0 = Math.min(Math.abs((this.creetle.renderYawOffset - this.creetle.prevRenderYawOffset) * 0.15), 0.7);
         this.creetle.limbSwingAmount = (float)(this.creetle.limbSwingAmount + (d0 - this.creetle.limbSwingAmount) * 0.4F);
         this.creetle.limbSwing = this.creetle.limbSwing + this.creetle.limbSwingAmount;
         this.creetle.distanceWalkedOnStepModified = (float)(this.creetle.distanceWalkedOnStepModified + d0 * 0.1);
         if (this.creetle.distanceWalkedOnStepModified > SHReflection.nextStepDistanceField.get(this.creetle).intValue()) {
            SHReflection.nextStepDistanceField.set(this.creetle, (int)this.creetle.distanceWalkedOnStepModified + 1);
            this.creetle.playStepSound(this.x, this.y, this.z, this.getBlockType());
         }

         this.creetle.yRotO = this.creetle.yRot;
         this.creetle.prevRotationYawHead = this.creetle.rotationYawHead;
         this.creetle.prevRenderYawOffset = this.creetle.renderYawOffset;
         this.creetle.xRotO = this.creetle.xRot;
         Player player = null;
         float range = 8.0F * (1.0F + this.getFoodLevel() / 8.0F);
         double maxDist = -1.0;

         for (Player player1 : this.level.players()) {
            if (this.customName == null || this.customName.equals(player1.getName().getString())) {
               double dist = player1.distanceToSqr(this.x + 0.5F, this.y + 0.5F, this.z + 0.5F);
               if (dist < range * range && (maxDist == -1.0 || dist < maxDist)) {
                  maxDist = dist;
                  player = player1;
               }
            }
         }

         if (player != null) {
            this.creetle.getLookHelper().setLookPositionWithEntity(player, 20.0F, 20.0F);
            this.creetle.setAngry(true);
            double dist = player.distanceTo(this.x + 0.5F, this.y + 0.5F, this.z + 0.5F) - 0.5;
            int i = 16 - Mth.ceil(dist / range * 15.0);
            if (this.power != i) {
               this.power = i;
               this.markDirty();
            }
         } else {
            this.creetle.setAngry(false);
            if (this.power != 0) {
               this.power = 0;
               this.markDirty();
            }
         }

         if (this.level.random.nextInt(1000) < ++this.creetle.livingSoundTime) {
            this.creetle.livingSoundTime = -this.creetle.getTalkInterval();
            this.creetle.playLivingSound();
         }

         this.creetle.getLookHelper().onUpdateLook();
         this.creetle.renderYawOffset = this.creetle.rotationYawHead;
         this.creetle.onGround = true;

         while (this.creetle.yRot - this.creetle.yRotO < -180.0F) {
            this.creetle.yRotO -= 360.0F;
         }

         while (this.creetle.yRot - this.creetle.yRotO >= 180.0F) {
            this.creetle.yRotO += 360.0F;
         }

         while (this.creetle.renderYawOffset - this.creetle.prevRenderYawOffset < -180.0F) {
            this.creetle.prevRenderYawOffset -= 360.0F;
         }

         while (this.creetle.renderYawOffset - this.creetle.prevRenderYawOffset >= 180.0F) {
            this.creetle.prevRenderYawOffset += 360.0F;
         }

         while (this.creetle.xRot - this.creetle.xRotO < -180.0F) {
            this.creetle.xRotO -= 360.0F;
         }

         while (this.creetle.xRot - this.creetle.xRotO >= 180.0F) {
            this.creetle.xRotO += 360.0F;
         }

         while (this.creetle.rotationYawHead - this.creetle.prevRotationYawHead < -180.0F) {
            this.creetle.prevRotationYawHead -= 360.0F;
         }

         while (this.creetle.rotationYawHead - this.creetle.prevRotationYawHead >= 180.0F) {
            this.creetle.prevRotationYawHead += 360.0F;
         }
      }
   }

   public EntityCreetle getCreetle() {
      return this.creetle;
   }

   public int getFoodLevel() {
      return this.foodLevel;
   }

   public void setFoodLevel(int foodLevel) {
      this.foodLevel = foodLevel;
   }

   public int getPower() {
      return this.power;
   }

   public float getScale() {
      return 0.8F + 1.2F * (this.getFoodLevel() / 8.0F);
   }

   public String getCustomName() {
      return this.customName;
   }

   public void setCustomName(String customName) {
      this.customName = customName;
   }

   public void feed() {
      if (++this.foodLevel >= 8) {
         EntityCreetle entity = new EntityCreetle(this.level);
         entity.refreshDimensions(2);
         entity.moveTo(
            this.creetle.getX(), this.creetle.getY(), this.creetle.getZ(), this.creetle.renderYawOffset, this.creetle.xRot
         );
         entity.renderYawOffset = this.creetle.renderYawOffset;
         if (this.customName != null) {
            entity.setCustomName(this.customName);
         }

         this.level.onRemove(this.x, this.y, this.z, false);
         this.level.addFreshEntity(entity);
      } else {
         this.markDirty();
      }
   }

   public void validate() {
      super.validate();
      if (this.creetle == null) {
         this.creetle = new EntityCreetle(this.level);
      }

      this.creetle.moveTo(this.x + 0.5, this.y, this.z + 0.5, 0.0F, 0.0F);
   }

   public void invalidate() {
      super.invalidate();
      if (this.creetle != null) {
         this.creetle.discard();
         this.creetle = null;
      }
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
      nbt.putInt("Food", this.foodLevel);
      nbt.putInt("Power", this.power);
      if (this.customName != null) {
         nbt.putString("CustomName", this.customName);
      }
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
      this.foodLevel = nbt.getInt("Food");
      this.power = nbt.getInt("Power");
      if (nbt.contains("CustomName", 8)) {
         this.customName = nbt.getString("CustomName");
      }
   }
}
