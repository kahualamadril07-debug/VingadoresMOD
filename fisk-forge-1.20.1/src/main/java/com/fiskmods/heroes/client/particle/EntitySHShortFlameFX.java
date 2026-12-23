package com.fiskmods.heroes.client.particle;

import net.minecraft.client.particle.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.level.Level;

public class EntitySHShortFlameFX extends EntityFX {
   private float flameScale;

   public EntitySHShortFlameFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.motionX * 0.01F + motionX;
      this.motionY = this.motionY * 0.01F + motionY;
      this.motionZ = this.motionZ * 0.01F + motionZ;
      double d6 = x + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
      d6 = y + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
      d6 = z + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.05F;
      this.flameScale = this.particleScale;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleMaxAge = (int)(2.0 / (Math.random() * 0.8 + 0.2)) + 2;
      this.noClip = false;
      this.setParticleTextureIndex(48);
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f6 = (this.particleAge + partialTicks) / this.particleMaxAge;
      this.particleScale = this.flameScale * (1.0F - f6 * f6 * 0.5F);
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public EntityFX multipleParticleScaleBy(float scale) {
      this.flameScale *= scale;
      return this;
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge) {
         this.setDead();
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.96F;
      this.motionY *= 0.96F;
      this.motionZ *= 0.96F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
      }
   }
}
