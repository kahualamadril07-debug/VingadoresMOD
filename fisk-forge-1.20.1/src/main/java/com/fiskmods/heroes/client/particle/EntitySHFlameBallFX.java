package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHFlameBallFX extends EntitySHFX {
   private float baseScale;

   public EntitySHFlameBallFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01 + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01 + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01 + motionZ;
      this.particleScale = this.baseScale = 1.3F + this.random.nextFloat() * 0.5F;
      this.particleMaxAge = (int)(3.0F / (this.random.nextFloat() * 0.8F + 0.2F)) + 4;
      this.noClip = false;
      this.setParticleTextureIndex(18 + this.random.nextInt(2));
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.particleAge + partialTicks) / this.particleMaxAge;
      this.particleAlpha = 1.0F - f5;
      this.particleScale = this.baseScale * (1.0F + f5 * f5 * 2.0F);
      this.particleBlue = 1.0F - f5 * f5;
      this.particleGreen = 1.0F - f5 * f5 * 0.6F;
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public EntityFX multipleParticleScaleBy(float scale) {
      this.baseScale *= scale;
      return this;
   }

   public int getBrightnessForRender(float partialTicks) {
      int i = super.getBrightnessForRender(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.particleAlpha * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   public float getBrightness(float partialTicks) {
      return Math.min(this.particleAlpha * 2.0F + super.getBrightness(partialTicks), 1.0F);
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.getDeltaMovement().x *= 0.96;
      this.getDeltaMovement().y *= 0.96;
      this.getDeltaMovement().z *= 0.96;
      if (this.onGround) {
         this.getDeltaMovement().x *= 0.7;
         this.getDeltaMovement().z *= 0.7;
      }
   }
}
