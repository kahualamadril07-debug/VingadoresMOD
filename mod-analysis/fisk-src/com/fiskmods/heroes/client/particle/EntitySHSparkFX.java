package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHSparkFX extends EntityFX {
   public EntitySHSparkFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.field_70159_w = motionX + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70181_x = motionY + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70179_y = motionZ + (float)(Math.random() * 2.0 - 1.0) * 0.05F;
      this.field_70552_h = 1.0F;
      this.field_70553_i = 0.1F + this.field_70146_Z.nextFloat() * 0.5F;
      this.field_70551_j = 0.0F;
      this.func_70536_a(this.field_70146_Z.nextInt(3));
      this.func_70105_a(0.02F, 0.02F);
      this.field_70544_f = this.field_70544_f * (this.field_70146_Z.nextFloat() * 0.5F + 1.0F);
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }

   public void func_70071_h_() {
      super.func_70071_h_();
      this.field_70181_x -= 0.05;
   }
}
