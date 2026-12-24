package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHFlightSmokeFX extends EntitySHSmokeFX {
   public EntitySHFlightSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.particleMaxAge = (int)(3.0 / (this.random.nextFloat() * 0.6 + 0.4));
      this.particleRed = this.particleGreen = this.particleBlue = this.random.nextFloat() * 0.2F + 0.2F;
      this.particleScale = 1.75F + this.random.nextFloat() * this.random.nextFloat() * 0.1F;
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      this.particleRed = (float)(this.particleRed + (0.4 - this.particleRed) / this.particleMaxAge);
      this.particleGreen = this.particleBlue = this.particleRed;
   }

   public static class Small extends EntitySHFlightSmokeFX {
      public Small(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
         super(world, x, y, z, motionX, motionY, motionZ);
         this.particleScale /= 1.5F;
      }
   }
}
