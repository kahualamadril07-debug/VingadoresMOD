package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHShortFlameFX extends EntityFX {
   private float flameScale;

   public EntitySHShortFlameFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01F + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01F + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01F + motionZ;
      double d6 = x + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      d6 = y + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      d6 = z + (this.random.nextFloat() - this.random.nextFloat()) * 0.05F;
      this.flameScale = this.particleScale;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleMaxAge = (int)(2.0 / (Math.random() * 0.8 + 0.2)) + 2;
      this.noClip = false;
      this.setParticleTextureIndex(48);
      this.xo = x;
      this.yo = y;
      this.zo = z;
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
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (this.particleAge++ >= this.particleMaxAge) {
         this.discard();
      }

      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.getDeltaMovement().x *= 0.96F;
      this.getDeltaMovement().y *= 0.96F;
      this.getDeltaMovement().z *= 0.96F;
      if (this.onGround) {
         this.getDeltaMovement().x *= 0.7F;
         this.getDeltaMovement().z *= 0.7F;
      }
   }
}
