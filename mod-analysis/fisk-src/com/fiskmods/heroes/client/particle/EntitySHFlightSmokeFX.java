package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHFlightSmokeFX extends EntitySHSmokeFX {
   public EntitySHFlightSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = motionX;
      this.field_70181_x = motionY;
      this.field_70179_y = motionZ;
      this.field_70547_e = (int)(3.0 / (this.field_70146_Z.nextFloat() * 0.6 + 0.4));
      this.field_70552_h = this.field_70553_i = this.field_70551_j = this.field_70146_Z.nextFloat() * 0.2F + 0.2F;
      this.field_70544_f = 1.75F + this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 0.1F;
      this.field_70145_X = false;
   }

   @Override
   public void func_70071_h_() {
      super.func_70071_h_();
      this.field_70552_h = (float)(this.field_70552_h + (0.4 - this.field_70552_h) / this.field_70547_e);
      this.field_70553_i = this.field_70551_j = this.field_70552_h;
   }

   public static class Small extends EntitySHFlightSmokeFX {
      public Small(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
         super(world, x, y, z, motionX, motionY, motionZ);
         this.field_70544_f /= 1.5F;
      }
   }
}
