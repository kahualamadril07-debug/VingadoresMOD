package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHEnergySmokeFX extends EntityFX {
   public EntitySHEnergySmokeFX(Level world, double x, double y, double z, double red, double green, double blue) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.motionX = this.motionY = this.motionZ = 0.0;
      this.particleScale = this.random.nextFloat() * this.random.nextFloat() * 1.0F + 1.0F;
      this.particleMaxAge = (int)(16.0 / (this.random.nextFloat() * 0.3 + 0.7)) + 2;
      this.particleRed = (float)red;
      this.particleGreen = (float)green;
      this.particleBlue = (float)blue;
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.particleAlpha = 0.5F - (this.particleAge + ClientRenderHandler.renderTick) / this.particleMaxAge * 0.2F;
      super.renderParticle(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
      this.zo = this.getZ();
      if (++this.particleAge >= this.particleMaxAge) {
         this.discard();
      }

      this.motionY = this.getDeltaMovement().y + (0.014 - this.random.nextFloat() * 0.02);
      this.move(this.getDeltaMovement().x, this.getDeltaMovement().y, this.getDeltaMovement().z);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      double d = 0.9;
      this.getDeltaMovement().x *= d;
      this.getDeltaMovement().y *= d;
      this.getDeltaMovement().z *= d;
      if (this.onGround) {
         this.getDeltaMovement().x *= 0.7;
         this.getDeltaMovement().z *= 0.7;
      }
   }
}
