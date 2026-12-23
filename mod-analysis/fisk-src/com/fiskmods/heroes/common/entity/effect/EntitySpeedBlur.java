package com.fiskmods.heroes.common.entity.effect;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.common.entity.INonBreathing;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.LinkedList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySpeedBlur extends EntityLivingBase implements INonSolid, INonBreathing {
   public EntityLivingBase anchorEntity;
   public JsonTrail trail;
   public float[] lightningFactor;
   public float[] particleFactor;
   public float[][] particleMotion;
   public float[][] particleOffset;
   public float[][] prevParticleOffset;
   public int progress;

   public EntitySpeedBlur(World world) {
      super(world);
      this.func_70105_a(0.1F, 0.1F);
      this.init();
   }

   public EntitySpeedBlur(World world, EntityLivingBase entity) {
      super(world);
      this.anchorEntity = entity;
      this.trail = SpeedsterHelper.getJsonTrail(entity);
      if (this.trail.lightning != null) {
         this.lightningFactor = new float[this.trail.lightning.get().getDensity() * 2 + 1];

         for (int i = 0; i < this.lightningFactor.length; i++) {
            this.lightningFactor[i] = (float)(this.lightningFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * this.field_70130_N);
         }
      }

      if (this.trail.particles != null) {
         this.particleFactor = new float[this.trail.particles.getDensity() * 2 + 1];
         this.particleMotion = new float[this.trail.particles.getDensity()][3];
         this.particleOffset = new float[this.trail.particles.getDensity()][3];
         this.prevParticleOffset = new float[this.trail.particles.getDensity()][3];

         for (int i = 0; i < this.particleFactor.length; i++) {
            this.particleFactor[i] = (float)(this.particleFactor[i] + (Math.random() * 2.0 - 1.0) / 2.0 * this.field_70130_N);
         }

         for (int i = 0; i < this.particleMotion.length; i++) {
            for (int j = 0; j < 3; j++) {
               this.particleMotion[i][j] = (float)(Math.random() * 2.0 - 1.0) * this.trail.particles.getMotion();
            }
         }
      }

      this.func_70012_b(entity.field_70169_q, entity.field_70167_r - entity.field_70129_M, entity.field_70166_s, entity.field_70177_z, entity.field_70125_A);
      this.func_70105_a(entity.field_70130_N, entity.field_70131_O);
      this.init();
      this.field_70173_aa = entity.field_70173_aa;
      this.field_70733_aJ = entity.field_70733_aJ;
      this.field_70732_aI = entity.field_70733_aJ;
      this.field_70760_ar = entity.field_70761_aq;
      this.field_70761_aq = entity.field_70761_aq;
      this.field_70758_at = entity.field_70759_as;
      this.field_70759_as = entity.field_70759_as;
      this.field_70127_C = entity.field_70125_A;
      this.field_70125_A = entity.field_70125_A;
      this.field_70721_aZ = entity.field_70721_aZ;
      this.field_70722_aY = entity.field_70721_aZ;
      this.field_70754_ba = entity.field_70754_ba;
   }

   public void init() {
      this.field_70145_X = true;
      this.field_70155_l = 10.0;
      this.field_70158_ak = true;
      this.field_70156_m = false;
   }

   public Vec3 getLightningPosVector(int index) {
      if (this.lightningFactor != null) {
         float f = this.trail.lightning.get().getDiffer() / 0.435F * this.anchorEntity.field_70130_N / 0.6F;
         return Vec3.func_72443_a(
            this.field_70165_t + this.lightningFactor[index % this.lightningFactor.length] * f,
            this.field_70163_u,
            this.field_70161_v + this.lightningFactor[(index + this.trail.lightning.get().getDensity()) % this.lightningFactor.length] * f
         );
      } else {
         return this.func_70666_h(1.0F);
      }
   }

   public float getLightningOffsetY(int index) {
      return this.lightningFactor != null ? this.lightningFactor[Math.min(index, this.lightningFactor.length - 1)] : 0.0F;
   }

   public Vec3 getParticlePosVector(int index) {
      if (this.particleFactor != null) {
         float scale = this.anchorEntity.field_70130_N / 0.6F;
         float f = this.trail.particles.getDiffer() / 0.435F * scale;
         return Vec3.func_72443_a(
            this.field_70165_t
               + this.particleFactor[index % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][0], this.prevParticleOffset[index][0]) * scale,
            this.field_70163_u + SHRenderHelper.interpolate(this.particleOffset[index][1], this.prevParticleOffset[index][1]) * scale,
            this.field_70161_v
               + this.particleFactor[(index + this.trail.particles.getDensity()) % this.particleFactor.length] * f
               + SHRenderHelper.interpolate(this.particleOffset[index][2], this.prevParticleOffset[index][2]) * scale
         );
      } else {
         return this.func_70666_h(1.0F);
      }
   }

   public boolean func_70027_ad() {
      return false;
   }

   public void func_70071_h_() {
      int fade = this.trail.fade;
      if (this.trail.particles != null) {
         fade = Math.max(fade, this.trail.particles.getFade());
      }

      if (++this.progress > fade) {
         this.func_70106_y();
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

   public boolean func_70067_L() {
      return false;
   }

   public boolean func_70104_M() {
      return false;
   }

   public boolean func_70089_S() {
      return !this.field_70128_L;
   }

   public void func_70606_j(float f) {
   }

   public boolean func_70039_c(NBTTagCompound nbttagcompound) {
      return false;
   }

   public void func_70037_a(NBTTagCompound nbttagcompound) {
   }

   public void func_70014_b(NBTTagCompound nbttagcompound) {
   }

   public ItemStack func_70694_bm() {
      return this.anchorEntity.func_70694_bm();
   }

   public ItemStack func_71124_b(int slot) {
      return this.anchorEntity.func_71124_b(slot);
   }

   public void func_70062_b(int slot, ItemStack stack) {
   }

   public ItemStack[] func_70035_c() {
      return new ItemStack[0];
   }
}
