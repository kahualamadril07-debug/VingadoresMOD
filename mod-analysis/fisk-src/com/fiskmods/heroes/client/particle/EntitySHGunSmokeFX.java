package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHGunSmokeFX extends EntitySHSmokeFX {
   public EntitySHGunSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70547_e = (int)(3.0 / (this.field_70146_Z.nextFloat() * 0.6 + 0.4));
      this.field_70552_h = this.field_70553_i = this.field_70551_j = this.field_70146_Z.nextFloat() * 0.2F + 0.2F;
      this.field_70544_f = 1.75F + this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 0.1F;
      this.field_70145_X = false;
   }

   @Override
   public void func_70071_h_() {
      this.field_70181_x -= 0.002;
      super.func_70071_h_();
      this.field_70552_h = (float)(this.field_70552_h + (0.4 - this.field_70552_h) / this.field_70547_e);
      this.field_70553_i = this.field_70551_j = this.field_70552_h;
   }
}
