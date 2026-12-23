package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHThickSmokeFX extends EntitySHSmokeFX {
   public EntitySHThickSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70544_f = this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 16.0F + 4.0F;
      this.field_70547_e = (int)(180.0 / (this.field_70146_Z.nextFloat() * 0.5 + 0.5)) + 2;
      this.field_70552_h = this.field_70553_i = this.field_70551_j = this.field_70146_Z.nextFloat() * 0.3F + 0.2F;
      this.field_70145_X = false;
   }

   @Override
   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.field_82339_as = 1.0F;
      this.field_70181_x = this.field_70181_x + 0.002 / this.field_70544_f * this.field_70146_Z.nextFloat();
      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      this.func_70536_a(7 - this.field_70546_d * 8 / this.field_70547_e);
      double d = 0.95;
      this.field_70159_w *= d;
      this.field_70181_x *= d;
      this.field_70179_y *= d;
      this.field_70544_f = this.field_70544_f - this.field_70544_f / this.field_70547_e;
      if (this.field_70122_E) {
         this.field_70159_w *= 0.7;
         this.field_70179_y *= 0.7;
      }
   }
}
