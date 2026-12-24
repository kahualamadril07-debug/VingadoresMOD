package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHBulletSparkFX extends EntityFX {
   public EntitySHBulletSparkFX(Level world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.motionX = motX + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.motionY = motY + this.random.nextDouble() * 2.0 * 0.2F;
      this.motionZ = motZ + (this.random.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.particleRed = 1.0F;
      this.particleGreen = 0.4F + this.random.nextFloat() * 0.2F;
      this.particleBlue = 0.2F;
      this.particleGravity = 2.0F;
      this.setParticleTextureIndex(this.random.nextInt(2));
      this.refreshDimensions(0.02F, 0.02F);
      this.particleScale = this.particleScale * (this.random.nextFloat() * 0.5F + 1.0F);
      this.particleMaxAge = (int)(3.0F / (this.random.nextFloat() * 0.6F + 0.4F));
   }

   public int getBrightnessForRender(float partialTicks) {
      int i = super.getBrightnessForRender(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.particleRed * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   public float getBrightness(float partialTicks) {
      return Math.min(this.particleRed * 2.0F + super.getBrightness(partialTicks), 1.0F);
   }

   public void onUpdate() {
      super.onUpdate();
      float t = 0.2F;
      this.particleRed = this.particleRed * (1.0F + (t / this.particleRed - 1.0F) / 10.0F);
      this.particleGreen = this.particleGreen * (1.0F + (t / this.particleGreen - 1.0F) / 8.0F);
      this.particleBlue = this.particleBlue + (t - this.particleBlue) / 10.0F;
      if (this.particleTextureIndexX > 0 && this.random.nextFloat() < 0.2F) {
         this.particleTextureIndexX = 0;
      }

      float f1 = 0.97F;
      this.getDeltaMovement().x *= f1;
      this.getDeltaMovement().y *= f1;
      this.getDeltaMovement().z *= f1;
   }
}
