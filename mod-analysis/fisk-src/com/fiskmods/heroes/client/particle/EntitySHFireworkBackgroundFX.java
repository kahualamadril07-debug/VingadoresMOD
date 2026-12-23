package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHFireworkBackgroundFX extends EntityFX {
   public EntitySHFireworkBackgroundFX(World world, double x, double y, double z, double r, double g, double b) {
      super(world, x, y, z);
      this.field_70547_e = 6;
      this.field_70544_f = 3.0F;
      this.func_70538_b((float)r, (float)g, (float)b);
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f1, float f2, float f3, float f4, float f5) {
      float minU = 0.25F;
      float maxU = minU + 0.25F;
      float minV = 0.125F;
      float maxV = minV + 0.25F;
      float f10 = this.field_70544_f * MathHelper.func_76126_a((this.field_70546_d + partialTicks - 1.0F) / this.field_70547_e * (float) Math.PI);
      this.field_82339_as = 0.8F - (this.field_70546_d + partialTicks - 1.0F) / this.field_70547_e;
      float x = (float)(this.field_70169_q + (this.field_70165_t - this.field_70169_q) * partialTicks - field_70556_an);
      float y = (float)(this.field_70167_r + (this.field_70163_u - this.field_70167_r) * partialTicks - field_70554_ao);
      float z = (float)(this.field_70166_s + (this.field_70161_v - this.field_70166_s) * partialTicks - field_70555_ap);
      tessellator.func_78369_a(this.field_70552_h, this.field_70553_i, this.field_70551_j, this.field_82339_as);
      tessellator.func_78374_a(x - f1 * f10 - f4 * f10, y - f2 * f10, z - f3 * f10 - f5 * f10, maxU, maxV);
      tessellator.func_78374_a(x - f1 * f10 + f4 * f10, y + f2 * f10, z - f3 * f10 + f5 * f10, maxU, minV);
      tessellator.func_78374_a(x + f1 * f10 + f4 * f10, y + f2 * f10, z + f3 * f10 + f5 * f10, minU, minV);
      tessellator.func_78374_a(x + f1 * f10 - f4 * f10, y - f2 * f10, z + f3 * f10 - f5 * f10, minU, maxV);
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }
}
