package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHEnergySmokeFX extends EntityFX {
   public EntitySHEnergySmokeFX(World world, double x, double y, double z, double red, double green, double blue) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.field_70159_w = this.field_70181_x = this.field_70179_y = 0.0;
      this.field_70544_f = this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 1.0F + 1.0F;
      this.field_70547_e = (int)(16.0 / (this.field_70146_Z.nextFloat() * 0.3 + 0.7)) + 2;
      this.field_70552_h = (float)red;
      this.field_70553_i = (float)green;
      this.field_70551_j = (float)blue;
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.field_82339_as = 0.5F - (this.field_70546_d + ClientRenderHandler.renderTick) / this.field_70547_e * 0.2F;
      super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.field_70181_x = this.field_70181_x + (0.014 - this.field_70146_Z.nextFloat() * 0.02);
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
