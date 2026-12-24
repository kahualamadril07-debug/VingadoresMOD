package com.fiskmods.heroes.client.particle;

import net.minecraft.client.Minecraft;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHFreezeRayFX extends EntityFX {
   private float flameScale;

   public EntitySHFreezeRayFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01F + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01F + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01F + motionZ;
      this.flameScale = this.particleScale;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.particleMaxAge = 3;
      this.noClip = false;
      this.setParticleTextureIndex(7);
      this.xo = x;
      this.yo = y;
      this.zo = z;
      if (motionY == 0.0) {
         int divider = 10;
         EntitySHFreezeRayFX entity = new EntitySHFreezeRayFX(
            world,
            x + (this.random.nextDouble() - 0.5) / divider,
            y + (this.random.nextDouble() - 0.5) / divider,
            z + (this.random.nextDouble() - 0.5) / divider,
            motionX,
            1.0,
            motionZ
         );
         entity.particleRed = 0.4F;
         entity.particleGreen = 0.70000005F;
         entity.particleBlue = 1.0F;
         entity.motionY = 0.0;
         Minecraft.getInstance().effectRenderer.addEffect(entity);
      }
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
         this.getDeltaMovement().x *= 0.7F;
         this.getDeltaMovement().z *= 0.7F;
      }
   }
}
