package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class EntitySHBigSmokeFX extends EntitySHTexturedFX {
   protected static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/particle/big_smoke.png");
   private float baseScale;

   public EntitySHBigSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = this.getDeltaMovement().x * 0.01 + motionX;
      this.motionY = this.getDeltaMovement().y * 0.01 + motionY;
      this.motionZ = this.getDeltaMovement().z * 0.01 + motionZ;
      this.particleScale = this.baseScale = 2.3F + this.random.nextFloat();
      this.particleMaxAge = (int)(5.0F / (this.random.nextFloat() * 0.8F + 0.2F)) + 4;
      this.noClip = false;
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   @Override
   public ResourceLocation getTexture() {
      return TEXTURE;
   }

   @Override
   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.particleAge + partialTicks) / this.particleMaxAge;
      int i = Mth.floor(f5 * 12.0F);
      this.minU = i % 4 / 4.0F;
      this.maxU = this.minU + 0.26F;
      this.minV = i / 4 / 4.0F;
      this.maxV = this.minV + 0.25F;
      this.particleAlpha = 1.0F - f5;
      this.particleScale = this.baseScale * (1.0F - f5 * f5 * 0.5F);
      this.particleRed = this.particleGreen = this.particleBlue = (1.0F - f5 * f5 * 1.2F) * 0.8F;
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.getDeltaMovement().y += 0.004F;
      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.getDeltaMovement().x *= 0.96;
      this.getDeltaMovement().y *= 0.96;
      this.getDeltaMovement().z *= 0.96;
   }
}
