package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHThickSmokeFX extends EntitySHSmokeFX {
   public EntitySHThickSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * 16.0F + 4.0F;
      this.particleMaxAge = (int)(180.0 / (this.rand.nextFloat() * 0.5 + 0.5)) + 2;
      this.particleRed = this.particleGreen = this.particleBlue = this.rand.nextFloat() * 0.3F + 0.2F;
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (++this.particleAge >= this.particleMaxAge) {
         this.setDead();
      }

      this.particleAlpha = 1.0F;
      this.motionY = this.motionY + 0.002 / this.particleScale * this.rand.nextFloat();
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      double d = 0.95;
      this.motionX *= d;
      this.motionY *= d;
      this.motionZ *= d;
      this.particleScale = this.particleScale - this.particleScale / this.particleMaxAge;
      if (this.onGround) {
         this.motionX *= 0.7;
         this.motionZ *= 0.7;
      }
   }
}
