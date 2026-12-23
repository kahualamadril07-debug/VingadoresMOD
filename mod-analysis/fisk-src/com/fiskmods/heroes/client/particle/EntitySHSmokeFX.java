package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public abstract class EntitySHSmokeFX extends EntityFX {
   public EntitySHSmokeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70181_x = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70179_y = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70552_h = this.field_70553_i = this.field_70551_j = this.field_70146_Z.nextFloat() * 0.3F + 0.7F;
      this.field_70544_f = this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 6.0F + 1.0F;
      this.field_70547_e = (int)(16.0 / (this.field_70146_Z.nextFloat() * 0.8 + 0.2)) + 2;
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
   }

   protected void func_70105_a(float width, float height) {
      double x = this.field_70165_t;
      double y = this.field_70163_u;
      double z = this.field_70161_v;
      super.func_70105_a(width, height);
      this.func_70107_b(x, y, z);
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.field_70181_x += 0.004;
      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      this.func_70536_a(7 - this.field_70546_d * 8 / this.field_70547_e);
      double d = 0.9;
      this.field_70159_w *= d;
      this.field_70181_x *= d;
      this.field_70179_y *= d;
      if (this.field_70122_E) {
         this.field_70159_w *= 0.7;
         this.field_70179_y *= 0.7;
      }
   }
}
