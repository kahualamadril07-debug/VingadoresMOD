package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.level.Level;

@SideOnly(Side.CLIENT)
public class EntitySHCryoSmokeFX extends EntitySHFreezeSmokeFX {
   public EntitySHCryoSmokeFX(Level world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.particleScale = this.rand.nextFloat() * this.rand.nextFloat() * 1.0F + 1.0F;
   }
}
