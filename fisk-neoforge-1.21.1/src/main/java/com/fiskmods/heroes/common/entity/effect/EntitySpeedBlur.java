package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Port fiel de EntitySpeedBlur (1.7.10): afterimage do velocista — estrutura fiel (anchorEntity/trail/fade);
 * original extends EntityLivingBase @SideOnly(CLIENT) — adaptado p/ Entity (1.21.1); render na fase 4.
 */
public class EntitySpeedBlur extends Entity {
   public LivingEntity anchorEntity;
   public JsonTrail trail = JsonTrail.DEFAULT;
   // fiel: contador de ticks da trilha (incrementado no onUpdate original;
   // o tick completo entra no lote de comportamento da entidade)
   public int progress;
   // fiéis: fatores aleatórios de raio/partículas da trilha (init no ctor)
   public float[] lightningFactor;
   public float[] particleFactor;
   public float[][] particleMotion;
   public float[][] particleOffset;
   public float[][] prevParticleOffset;

   public EntitySpeedBlur(EntityType<?> type, Level level) {
      super(type, level);
   }

   // fiel: construtor original EntitySpeedBlur(World, EntityLivingBase) — trilha
   // do velocista, fatores alocados pela densidade e pose copiada da âncora
   // (cópias de campos de pose do LivingBase 1.7 não se aplicam à shell Entity)
   public EntitySpeedBlur(Level level, LivingEntity anchor) {
      this(com.fiskmods.heroes.common.entity.SHEntities.SPEED_BLUR.get(), level);
      this.anchorEntity = anchor;
      this.trail = SpeedsterHelper.getJsonTrail(anchor);
      if (this.trail.lightning != null) {
         this.lightningFactor = new float[this.trail.lightning.get().getDensity() * 2 + 1];
         for (int i = 0; i < this.lightningFactor.length; i++) {
            this.lightningFactor[i] = (float)(this.lightningFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * anchor.getBbWidth());
         }
      }
      if (this.trail.particles != null) {
         this.particleFactor = new float[this.trail.particles.getDensity() * 2 + 1];
         this.particleMotion = new float[this.trail.particles.getDensity()][3];
         this.particleOffset = new float[this.trail.particles.getDensity()][3];
         this.prevParticleOffset = new float[this.trail.particles.getDensity()][3];
         for (int i = 0; i < this.particleFactor.length; i++) {
            this.particleFactor[i] = (float)(this.particleFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * anchor.getBbWidth());
         }
         for (int i = 0; i < this.particleMotion.length; i++) {
            for (int j = 0; j < 3; j++) {
               this.particleMotion[i][j] = (float)(Math.random() * 2.0 - 1.0) * this.trail.particles.getMotion();
            }
         }
      }
      this.setPos(anchor.xo, anchor.yo - anchor.getEyeHeight(), anchor.zo);
      this.setYRot(anchor.getYRot());
      this.setXRot(anchor.getXRot());
      this.tickCount = anchor.tickCount;
   }

   // fiel: getLightningPosVector original
   public net.minecraft.world.phys.Vec3 getLightningPosVector(int index) {
      if (this.lightningFactor != null) {
         float f = this.trail.lightning.get().getDiffer() / 0.435F * this.anchorEntity.getBbWidth() / 0.6F;
         return new net.minecraft.world.phys.Vec3(
            this.getX() + this.lightningFactor[index % this.lightningFactor.length] * f,
            this.getY(),
            this.getZ() + this.lightningFactor[(index + this.trail.lightning.get().getDensity()) % this.lightningFactor.length] * f
         );
      } else {
         return this.getPosition(1.0F);
      }
   }

   // fiel: getLightningOffsetY original
   public float getLightningOffsetY(int index) {
      return this.lightningFactor != null ? this.lightningFactor[Math.min(index, this.lightningFactor.length - 1)] : 0.0F;
   }

   // fiel: getParticlePosVector original
   public net.minecraft.world.phys.Vec3 getParticlePosVector(int index) {
      if (this.particleFactor != null) {
         float scale = this.anchorEntity.getBbWidth() / 0.6F;
         float f = this.trail.particles.getDiffer() / 0.435F * scale;
         return new net.minecraft.world.phys.Vec3(
            this.getX()
               + this.particleFactor[index % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][0], this.prevParticleOffset[index][0]) * scale,
            this.getY() + SHRenderHelper.interpolate(this.particleOffset[index][1], this.prevParticleOffset[index][1]) * scale,
            this.getZ()
               + this.particleFactor[(index + this.trail.particles.getDensity()) % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][2], this.prevParticleOffset[index][2]) * scale
         );
      } else {
         return this.getPosition(1.0F);
      }
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      // fiel: dados sincronizados (render na fase 4)
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
   }
}
