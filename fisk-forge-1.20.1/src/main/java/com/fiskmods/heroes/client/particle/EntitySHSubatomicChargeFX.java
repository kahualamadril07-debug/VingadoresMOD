package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHSubatomicChargeFX extends EntitySHFX {
   private float flameScale;

   public EntitySHSubatomicChargeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01F + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01F + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01F + motionZ;
      this.flameScale = this.particleScale;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.particleMaxAge = 20;
      this.noClip = true;
      this.setParticleTextureIndex(17);
   }

   public void renderParticle(Tessellator tesselator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.particleAge + partialTicks) / this.particleMaxAge;
      this.particleScale = this.flameScale * (1.0F - f5 * f5 * 0.5F) * 0.75F;
      super.renderParticle(tesselator, partialTicks, f, f1, f2, f3, f4);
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
         this.discard();
      }
   }
}
