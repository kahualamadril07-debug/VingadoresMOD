package com.fiskmods.heroes.client.particle;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySHSubatomicChargeFX extends EntitySHFX {
   private float flameScale;

   public EntitySHSubatomicChargeFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = this.field_70159_w * 0.01F + motionX;
      this.field_70181_x = this.field_70181_x * 0.01F + motionY;
      this.field_70179_y = this.field_70179_y * 0.01F + motionZ;
      this.flameScale = this.field_70544_f;
      this.field_70552_h = 1.0F;
      this.field_70553_i = 1.0F;
      this.field_70551_j = 1.0F;
      this.field_70547_e = 20;
      this.field_70145_X = true;
      this.func_70536_a(17);
   }

   public void func_70539_a(Tessellator tesselator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float f5 = (this.field_70546_d + partialTicks) / this.field_70547_e;
      this.field_70544_f = this.flameScale * (1.0F - f5 * f5 * 0.5F) * 0.75F;
      super.func_70539_a(tesselator, partialTicks, f, f1, f2, f3, f4);
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (this.field_70546_d++ >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      this.field_70159_w *= 0.96F;
      this.field_70181_x *= 0.96F;
      this.field_70179_y *= 0.96F;
      if (this.field_70122_E) {
         this.func_70106_y();
      }
   }
}
