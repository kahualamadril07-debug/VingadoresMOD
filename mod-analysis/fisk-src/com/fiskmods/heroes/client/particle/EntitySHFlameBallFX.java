package com.fiskmods.heroes.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySHFlameBallFX extends EntitySHFX {
   private float baseScale;

   public EntitySHFlameBallFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = this.field_70159_w * 0.01 + motionX;
      this.field_70181_x = this.field_70181_x * 0.01 + motionY;
      this.field_70179_y = this.field_70179_y * 0.01 + motionZ;
      this.field_70544_f = this.baseScale = 1.3F + this.field_70146_Z.nextFloat() * 0.5F;
      this.field_70547_e = (int)(3.0F / (this.field_70146_Z.nextFloat() * 0.8F + 0.2F)) + 4;
      this.field_70145_X = false;
      this.func_70536_a(18 + this.field_70146_Z.nextInt(2));
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.field_70546_d + partialTicks) / this.field_70547_e;
      this.field_82339_as = 1.0F - f5;
      this.field_70544_f = this.baseScale * (1.0F + f5 * f5 * 2.0F);
      this.field_70551_j = 1.0F - f5 * f5;
      this.field_70553_i = 1.0F - f5 * f5 * 0.6F;
      super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public EntityFX func_70541_f(float scale) {
      this.baseScale *= scale;
      return this;
   }

   public int func_70070_b(float partialTicks) {
      int i = super.func_70070_b(partialTicks);
      return Math.min((i & 0xFF) + (int)(this.field_82339_as * 2.0F * 255.0F), 240) | (i >> 16 & 0xFF) << 16;
   }

   public float func_70013_c(float partialTicks) {
      return Math.min(this.field_82339_as * 2.0F + super.func_70013_c(partialTicks), 1.0F);
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      this.field_70159_w *= 0.96;
      this.field_70181_x *= 0.96;
      this.field_70179_y *= 0.96;
      if (this.field_70122_E) {
         this.field_70159_w *= 0.7;
         this.field_70179_y *= 0.7;
      }
   }
}
