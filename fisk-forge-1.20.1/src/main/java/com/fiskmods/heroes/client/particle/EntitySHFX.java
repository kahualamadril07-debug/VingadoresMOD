package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.compat.EntityFX;
import net.minecraft.world.level.Level;

public class EntitySHFX extends EntityFX {
   protected EntitySHFX(Level world, double x, double y, double z) {
      super(world, x, y, z);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   public EntitySHFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.xo = x;
      this.yo = y;
      this.zo = z;
   }

   protected void refreshDimensions(float width, float height) {
      double x = this.getX();
      double y = this.getY();
      double z = this.getZ();
      super.refreshDimensions(width, height);
      this.setPos(x, y, z);
   }

   public int getFXLayer() {
      return 4;
   }

   public void setParticleTextureIndex(int index) {
      this.particleTextureIndexX = index % 16;
      this.particleTextureIndexY = index / 16;
   }
}
