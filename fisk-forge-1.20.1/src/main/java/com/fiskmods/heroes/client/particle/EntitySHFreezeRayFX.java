package com.fiskmods.heroes.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.level.Level;

public class EntitySHFreezeRayFX extends EntityFX {
   private float flameScale;

   public EntitySHFreezeRayFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.motionX * 0.01F + motionX;
      this.motionY = this.motionY * 0.01F + motionY;
      this.motionZ = this.motionZ * 0.01F + motionZ;
      this.flameScale = this.particleScale;
      this.particleRed = 1.0F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.particleMaxAge = 3;
      this.noClip = false;
      this.setParticleTextureIndex(7);
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
      if (motionY == 0.0) {
         int divider = 10;
         EntitySHFreezeRayFX entity = new EntitySHFreezeRayFX(
            world,
            x + (this.rand.nextDouble() - 0.5) / divider,
            y + (this.rand.nextDouble() - 0.5) / divider,
            z + (this.rand.nextDouble() - 0.5) / divider,
            motionX,
            1.0,
            motionZ
         );
         entity.particleRed = 0.4F;
         entity.particleGreen = 0.70000005F;
         entity.particleBlue = 1.0F;
         entity.motionY = 0.0;
         Minecraft.getMinecraft().effectRenderer.addEffect(entity);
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
