package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

public class EntitySHBlueFlameFX extends EntitySHFX {
   private float flameScale;

   public EntitySHBlueFlameFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.flameScale = this.particleScale;
      this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
      this.particleMaxAge = (int)(5.0 / (Math.random() * 0.25 + 0.75));
      this.noClip = false;
      this.setParticleTextureIndex(0);
   }

   public void renderParticle(Tessellator tesselator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.particleAge + partialTicks) / this.particleMaxAge;
      this.particleScale = this.flameScale * (1.0F - f5 * f5 * 0.5F);
      super.renderParticle(tesselator, partialTicks, f, f1, f2, f3, f4);
   }

   public EntityFX multipleParticleScaleBy(float scale) {
      this.flameScale *= scale;
      return super.multipleParticleScaleBy(scale);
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
