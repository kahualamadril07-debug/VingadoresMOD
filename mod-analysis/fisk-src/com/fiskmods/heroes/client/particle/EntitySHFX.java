package com.fiskmods.heroes.client.particle;

import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

public class EntitySHFX extends EntityFX {
   protected EntitySHFX(World world, double x, double y, double z) {
      super(world, x, y, z);
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
   }

   public EntitySHFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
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

   public int func_70537_b() {
      return 4;
   }

   public void func_70536_a(int index) {
      this.field_94054_b = index % 16;
      this.field_94055_c = index / 16;
   }
}
