package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHQuantumParticleFX extends EntityFX {
   public EntitySHQuantumParticleFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01 + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01 + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01 + motionZ;
      this.particleRed = 0.2F + this.random.nextFloat() * 0.6F;
      this.particleGreen = 0.7F;
      this.particleBlue = 0.3F;
      this.particleScale = (this.random.nextFloat() * 0.2F + 0.8F) * 4.0F;
      this.particleMaxAge = (int)(20.0F / (this.random.nextFloat() * 0.9F + 0.1F));
      this.particleAlpha = 0.5F;
      this.noClip = true;
      this.setParticleTextureIndex(this.random.nextInt(2));
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.particleAlpha = 0.8F * FiskMath.animate(this.particleAge + partialTicks, this.particleMaxAge, 0.0F, 4.0F, 4.0F);
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }
}
