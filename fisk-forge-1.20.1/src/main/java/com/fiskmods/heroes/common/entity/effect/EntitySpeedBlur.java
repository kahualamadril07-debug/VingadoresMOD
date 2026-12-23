package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.LinkedList;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySpeedBlur extends LivingEntity implements INonSolid, INonBreathing {
   public LivingEntity anchorEntity;
   public JsonTrail trail;
   public float[] lightningFactor;
   public float[] particleFactor;
   public float[][] particleMotion;
   public float[][] particleOffset;
   public float[][] prevParticleOffset;
   public int progress;

   public EntitySpeedBlur(Level world) {
      super(world);
      this.setSize(0.1F, 0.1F);
      this.init();
   }

   public EntitySpeedBlur(Level world, LivingEntity entity) {
      super(world);
      this.anchorEntity = entity;
      this.trail = SpeedsterHelper.getJsonTrail(entity);
      if (this.trail.lightning != null) {
         this.lightningFactor = new float[this.trail.lightning.get().getDensity() * 2 + 1];

         for (int i = 0; i < this.lightningFactor.length; i++) {
            this.lightningFactor[i] = (float)(this.lightningFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * this.width);
         }
      }

      if (this.trail.particles != null) {
         this.particleFactor = new float[this.trail.particles.getDensity() * 2 + 1];
         this.particleMotion = new float[this.trail.particles.getDensity()][3];
         this.particleOffset = new float[this.trail.particles.getDensity()][3];
         this.prevParticleOffset = new float[this.trail.particles.getDensity()][3];

         for (int i = 0; i < this.particleFactor.length; i++) {
            this.particleFactor[i] = (float)(this.particleFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * this.width);
         }

         for (int i = 0; i < this.particleMotion.length; i++) {
            for (int j = 0; j < 3; j++) {
               this.particleMotion[i][j] = (float)(Math.random() * 2.0 - 1.0) * this.trail.particles.getMotion();
            }
         }
      }

      this.setLocationAndAngles(entity.prevPosX, entity.prevPosY - entity.yOffset, entity.prevPosZ, entity.rotationYaw, entity.rotationPitch);
      this.setSize(entity.width, entity.height);
      this.init();
      this.ticksExisted = entity.ticksExisted;
      this.swingProgress = entity.swingProgress;
      this.prevSwingProgress = entity.swingProgress;
      this.prevRenderYawOffset = entity.renderYawOffset;
      this.renderYawOffset = entity.renderYawOffset;
      this.prevRotationYawHead = entity.rotationYawHead;
      this.rotationYawHead = entity.rotationYawHead;
      this.prevRotationPitch = entity.rotationPitch;
      this.rotationPitch = entity.rotationPitch;
      this.limbSwingAmount = entity.limbSwingAmount;
      this.prevLimbSwingAmount = entity.limbSwingAmount;
      this.limbSwing = entity.limbSwing;
   }

   public void init() {
      this.noClip = true;
      this.renderDistanceWeight = 10.0;
      this.ignoreFrustumCheck = true;
      this.preventEntitySpawning = false;
   }

   public Vec3 getLightningPosVector(int index) {
      if (this.lightningFactor != null) {
         float f = this.trail.lightning.get().getDiffer() / 0.435F * this.anchorEntity.width / 0.6F;
         return Vec3.createVectorHelper(
            this.posX + this.lightningFactor[index % this.lightningFactor.length] * f,
            this.posY,
            this.posZ + this.lightningFactor[(index + this.trail.lightning.get().getDensity()) % this.lightningFactor.length] * f
         );
      } else {
         return this.getPosition(1.0F);
      }
   }

   public float getLightningOffsetY(int index) {
      return this.lightningFactor != null ? this.lightningFactor[Math.min(index, this.lightningFactor.length - 1)] : 0.0F;
   }

   public Vec3 getParticlePosVector(int index) {
      if (this.particleFactor != null) {
         float scale = this.anchorEntity.width / 0.6F;
         float f = this.trail.particles.getDiffer() / 0.435F * scale;
         return Vec3.createVectorHelper(
            this.posX
               + this.particleFactor[index % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][0], this.prevParticleOffset[index][0]) * scale,
            this.posY + SHRenderHelper.interpolate(this.particleOffset[index][1], this.prevParticleOffset[index][1]) * scale,
            this.posZ
               + this.particleFactor[(index + this.trail.particles.getDensity()) % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][2], this.prevParticleOffset[index][2]) * scale
         );
      } else {
         return this.getPosition(1.0F);
      }
   }

   public boolean isBurning() {
      return false;
   }

   public void onUpdate() {
      int fade = this.trail.fade;
      if (this.trail.particles != null) {
         fade = Math.max(fade, this.trail.particles.getFade());
      }

      if (++this.progress > fade) {
         this.setDead();
         LinkedList<EntitySpeedBlur> list = TrailHandler.getTrail(this.anchorEntity);
         if (list.contains(this)) {
            list.remove(this);
            TrailHandler.trailData.put(this.anchorEntity, list);
         }
      } else {
         if (this.particleMotion != null) {
            for (int i = 0; i < this.particleMotion.length; i++) {
               for (int j = 0; j < 3; j++) {
                  this.prevParticleOffset[i][j] = this.particleOffset[i][j];
                  this.particleOffset[i][j] = this.particleOffset[i][j] + this.particleMotion[i][j];
                  this.particleMotion[i][j] = this.particleMotion[i][j] * this.trail.particles.getSpeed();
               }
            }
         }
      }
   }

   public boolean shouldRenderInPass(int pass) {
      return pass == 1;
   }

   public boolean canBeCollidedWith() {
      return false;
   }

   public boolean canBePushed() {
      return false;
   }

   public boolean isEntityAlive() {
      return !this.isDead;
   }

   public void setHealth(float f) {
   }

   public boolean writeToNBTOptional(CompoundTag nbttagcompound) {
      return false;
   }

   public void readEntityFromNBT(CompoundTag nbttagcompound) {
   }

   public void writeEntityToNBT(CompoundTag nbttagcompound) {
   }

   public ItemStack getHeldItem() {
      return this.anchorEntity.getHeldItem();
   }

   public ItemStack getEquipmentInSlot(int slot) {
      return this.anchorEntity.getEquipmentInSlot(slot);
   }

   public void setCurrentItemOrArmor(int slot, ItemStack stack) {
   }

   public ItemStack[] getInventory() {
      return new ItemStack[0];
   }
}
