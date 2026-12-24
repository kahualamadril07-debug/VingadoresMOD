package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.EntityFX;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.client.compat.GL11;

@SideOnly(Side.CLIENT)
public class EntitySHDwarfStarEnergyFX extends EntityFX {
   public EntitySHDwarfStarEnergyFX(Level world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, motX, motY, motZ);
      this.motionX = motX;
      this.motionY = motY;
      this.motionZ = motZ;
      float f = 0.7F + 0.3F * this.random.nextFloat();
      this.particleRed = this.particleGreen = 0.4F * f;
      this.particleBlue = f;
      this.setParticleTextureIndex(7);
      this.particleScale = this.particleScale * (1.5F + this.random.nextFloat() * 0.6F);
      this.particleMaxAge = (int)(5.0 / (this.random.nextFloat() * 0.5F + 0.7F));
      this.particleGravity = 0.0F;
      this.noClip = false;
   }

   public void renderParticle(Tessellator tessellator, float partialTicks, float rx, float rz, float ryz, float rxy, float rxz) {
      tessellator.draw();
      GL11.glBlendFunc(770, 32772);
      tessellator.startDrawingQuads();
      tessellator.setBrightness(this.getBrightnessForRender(partialTicks));
      float f0 = this.particleScale;
      float f1 = this.particleAlpha;
      float f = (this.particleAge - 1 + partialTicks) / this.particleMaxAge;
      this.particleScale *= 1.0F + 2.0F * f;
      this.particleAlpha = Math.min(2.0F - 2.0F * f, 1.0F);
      super.renderParticle(tessellator, partialTicks, rx, rz, ryz, rxy, rxz);
      this.particleScale = f0;
      this.particleAlpha = f1;
      tessellator.draw();
      GL11.glBlendFunc(770, 771);
      tessellator.startDrawingQuads();
   }

   public int getBrightnessForRender(float partialTicks) {
      return 15728880;
   }

   public float getBrightness(float partialTicks) {
      return 1.0F;
   }

   public void onUpdate() {
      this.setParticleTextureIndex(7 - this.particleAge * 7 / this.particleMaxAge);
      this.particleAlpha = this.particleAlpha + (this.random.nextFloat() * 2.0F - 1.0F) / 20.0F;
      if (this.random.nextFloat() < 0.03F) {
         float f = 0.9F;
         float f1 = 0.15F;
         double mx = this.getDeltaMovement().x * f + (this.random.nextFloat() - 0.5F) * f1;
         double my = this.getDeltaMovement().y * f + (this.random.nextFloat() - 0.5F) * f1 - 0.2;
         double mz = this.getDeltaMovement().z * f + (this.random.nextFloat() - 0.5F) * f1;
         EntitySHDwarfStarEnergyFX particle = new EntitySHDwarfStarEnergyFX(
            this.level, this.getX(), this.getY(), this.getZ(), mx, my, mz
         );
         particle.particleAlpha = this.particleAlpha * 0.6F;
         particle.particleScale = this.particleScale * 0.8F;
         SHParticlesClient.spawnParticleClient(particle);
      }

      if (this.random.nextFloat() < 0.01F) {
         this.level.spawnParticle("explode", this.getX(), this.getY(), this.getZ(), 0.0, 0.0, 0.0);
      }

      float f = 0.75F;
      this.getDeltaMovement().x *= f;
      this.getDeltaMovement().y *= f;
      this.getDeltaMovement().z *= f;
      super.onUpdate();
   }
}
