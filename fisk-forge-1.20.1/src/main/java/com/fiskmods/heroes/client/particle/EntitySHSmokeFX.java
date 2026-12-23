package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public abstract class EntitySHSmokeFX extends EntityFX {
   public EntitySHSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionY = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.motionZ = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.particleRed = this.particleGreen = this.particleBlue = this.rand.nextFloat() * 0.3F + 0.7F;
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * 6.0F + 1.0F;
      this.particleMaxAge = (int)(16.0 / (this.rand.nextFloat() * 0.8 + 0.2)) + 2;
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
   }

   protected void setSize(float width, float height) {
      double x = this.posX;
      double y = this.posY;
      double z = this.posZ;
      super.setSize(width, height);
      this.setPosition(x, y, z);
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (++this.particleAge >= this.particleMaxAge) {
         this.setDead();
      }

      this.motionY += 0.004;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.setParticleTextureIndex(7 - this.particleAge * 8 / this.particleMaxAge);
      double d = 0.9;
      this.motionX *= d;
      this.motionY *= d;
      this.motionZ *= d;
      if (this.onGround) {
         this.motionX *= 0.7;
         this.motionZ *= 0.7;
      }
   }
}
