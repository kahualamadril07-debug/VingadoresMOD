package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHBulletSparkFX extends EntityFX {
   public EntitySHBulletSparkFX(World world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.field_70159_w = motX + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.field_70181_x = motY + this.field_70146_Z.nextDouble() * 2.0 * 0.2F;
      this.field_70179_y = motZ + (this.field_70146_Z.nextDouble() * 2.0 - 1.0) * 0.2F;
      this.field_70552_h = 1.0F;
      this.field_70553_i = 0.4F + this.field_70146_Z.nextFloat() * 0.2F;
      this.field_70551_j = 0.2F;
      this.field_70545_g = 2.0F;
      this.func_70536_a(this.field_70146_Z.nextInt(2));
      this.func_70105_a(0.02F, 0.02F);
      this.field_70544_f = this.field_70544_f * (this.field_70146_Z.nextFloat() * 0.5F + 1.0F);
      this.field_70547_e = (int)(3.0F / (this.field_70146_Z.nextFloat() * 0.6F + 0.4F));
   }

   public int func_70070_b(float partialTicks) {
      int i = super.func_70070_b(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.field_70552_h * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   public float func_70013_c(float partialTicks) {
      return Math.min(this.field_70552_h * 2.0F + super.func_70013_c(partialTicks), 1.0F);
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      float t = 0.2F;
      this.field_70552_h = this.field_70552_h * (1.0F + (t / this.field_70552_h - 1.0F) / 10.0F);
      this.field_70553_i = this.field_70553_i * (1.0F + (t / this.field_70553_i - 1.0F) / 8.0F);
      this.field_70551_j = this.field_70551_j + (t - this.field_70551_j) / 10.0F;
      if (this.field_94054_b > 0 && this.field_70146_Z.nextFloat() < 0.2F) {
         this.field_94054_b = 0;
      }

      float f1 = 0.97F;
      this.field_70159_w *= f1;
      this.field_70181_x *= f1;
      this.field_70179_y *= f1;
   }
}
