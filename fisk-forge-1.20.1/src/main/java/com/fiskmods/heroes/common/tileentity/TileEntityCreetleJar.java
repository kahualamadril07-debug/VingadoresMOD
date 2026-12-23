package com.fiskmods.heroes.common.tileentity;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import net.minecraft.world.level.entity.player.Player;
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
            this.creetle.playStepSound(this.xCoord, this.yCoord, this.zCoord, this.getBlockType());
         }

         this.creetle.prevRotationYaw = this.creetle.rotationYaw;
         this.creetle.prevRotationYawHead = this.creetle.rotationYawHead;
         this.creetle.prevRenderYawOffset = this.creetle.renderYawOffset;
         this.creetle.prevRotationPitch = this.creetle.rotationPitch;
         Player player = null;
         float range = 8.0F * (1.0F + this.getFoodLevel() / 8.0F);
         double maxDist = -1.0;

         for (Player player1 : this.worldObj.playerEntities) {
            if (this.customName == null || this.customName.equals(player1.getCommandSenderName())) {
               double dist = player1.getDistanceSq(this.xCoord + 0.5F, this.yCoord + 0.5F, this.zCoord + 0.5F);
               if (dist < range * range && (maxDist == -1.0 || dist < maxDist)) {
                  maxDist = dist;
                  player = player1;
               }
            }
         }

         if (player != null) {
            this.creetle.getLookHelper().setLookPositionWithEntity(player, 20.0F, 20.0F);
            this.creetle.setAngry(true);
            double dist = player.getDistance(this.xCoord + 0.5F, this.yCoord + 0.5F, this.zCoord + 0.5F) - 0.5;
            int i = 16 - Mth.ceiling_double_int(dist / range * 15.0);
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

         if (this.worldObj.rand.nextInt(1000) < ++this.creetle.livingSoundTime) {
            this.creetle.livingSoundTime = -this.creetle.getTalkInterval();
            this.creetle.playLivingSound();
         }

         this.creetle.getLookHelper().onUpdateLook();
         this.creetle.renderYawOffset = this.creetle.rotationYawHead;
         this.creetle.onGround = true;

         while (this.creetle.rotationYaw - this.creetle.prevRotationYaw < -180.0F) {
            this.creetle.prevRotationYaw -= 360.0F;
         }

         while (this.creetle.rotationYaw - this.creetle.prevRotationYaw >= 180.0F) {
            this.creetle.prevRotationYaw += 360.0F;
         }

         while (this.creetle.renderYawOffset - this.creetle.prevRenderYawOffset < -180.0F) {
            this.creetle.prevRenderYawOffset -= 360.0F;
         }

         while (this.creetle.renderYawOffset - this.creetle.prevRenderYawOffset >= 180.0F) {
            this.creetle.prevRenderYawOffset += 360.0F;
         }

         while (this.creetle.rotationPitch - this.creetle.prevRotationPitch < -180.0F) {
            this.creetle.prevRotationPitch -= 360.0F;
         }

         while (this.creetle.rotationPitch - this.creetle.prevRotationPitch >= 180.0F) {
            this.creetle.prevRotationPitch += 360.0F;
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
         EntityCreetle entity = new EntityCreetle(this.worldObj);
         entity.setSize(2);
         entity.setLocationAndAngles(
            this.creetle.posX, this.creetle.posY, this.creetle.posZ, this.creetle.renderYawOffset, this.creetle.rotationPitch
         );
         entity.renderYawOffset = this.creetle.renderYawOffset;
         if (this.customName != null) {
            entity.setCustomNameTag(this.customName);
         }

         this.worldObj.breakBlock(this.xCoord, this.yCoord, this.zCoord, false);
         this.worldObj.spawnEntityInWorld(entity);
      } else {
         this.markDirty();
      }
   }

   public void validate() {
      super.validate();
      if (this.creetle == null) {
         this.creetle = new EntityCreetle(this.worldObj);
      }

      this.creetle.setLocationAndAngles(this.xCoord + 0.5, this.yCoord, this.zCoord + 0.5, 0.0F, 0.0F);
   }

   public void invalidate() {
      super.invalidate();
      if (this.creetle != null) {
         this.creetle.setDead();
         this.creetle = null;
      }
   }

   @Override
   protected void writeCustomNBT(CompoundTag nbt) {
      nbt.setInteger("Food", this.foodLevel);
      nbt.setInteger("Power", this.power);
      if (this.customName != null) {
         nbt.setString("CustomName", this.customName);
      }
   }

   @Override
   protected void readCustomNBT(CompoundTag nbt) {
      this.foodLevel = nbt.getInteger("Food");
      this.power = nbt.getInteger("Power");
      if (nbt.hasKey("CustomName", 8)) {
         this.customName = nbt.getString("CustomName");
      }
   }
}
