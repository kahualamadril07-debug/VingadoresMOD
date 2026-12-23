package com.fiskmods.heroes.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.level.level.Level;

public class EntitySHFX extends EntityFX {
   protected EntitySHFX(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
   }

   public EntitySHFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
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

   public int getFXLayer() {
      return 4;
   }

   public void setParticleTextureIndex(int index) {
      this.particleTextureIndexX = index % 16;
      this.particleTextureIndexY = index / 16;
   }
}
