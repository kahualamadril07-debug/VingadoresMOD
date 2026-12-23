package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHFreezeSmokeFX extends EntitySHSmokeFX {
   public EntitySHFreezeSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * 16.0F + 1.0F;
      this.particleMaxAge = (int)(8.0 / (this.rand.nextFloat() * 0.8 + 0.2)) + 2;
      this.particleRed = this.rand.nextFloat() * 0.3F + 0.7F;
      this.particleGreen = 1.0F;
      this.particleBlue = 1.0F;
      this.noClip = false;
   }
}
