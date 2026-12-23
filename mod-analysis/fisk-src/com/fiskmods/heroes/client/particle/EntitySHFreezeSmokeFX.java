package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHFreezeSmokeFX extends EntitySHSmokeFX {
   public EntitySHFreezeSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70544_f = this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 16.0F + 1.0F;
      this.field_70547_e = (int)(8.0 / (this.field_70146_Z.nextFloat() * 0.8 + 0.2)) + 2;
      this.field_70552_h = this.field_70146_Z.nextFloat() * 0.3F + 0.7F;
      this.field_70553_i = 1.0F;
      this.field_70551_j = 1.0F;
      this.field_70145_X = false;
   }
}
