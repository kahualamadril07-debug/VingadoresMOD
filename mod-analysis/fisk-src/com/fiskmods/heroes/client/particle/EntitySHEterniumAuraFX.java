package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHEterniumAuraFX extends EntityFX {
   private final double originX;
   private final double originY;
   private final double originZ;
   private final int direction;

   public EntitySHEterniumAuraFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70552_h = 0.5F + this.field_70146_Z.nextFloat() * 0.5F;
      this.field_70553_i = this.field_70146_Z.nextFloat() * 0.4F;
      this.field_70551_j = 0.9F + this.field_70146_Z.nextFloat() * 0.1F;
      this.originX = x;
      this.originY = y;
      this.originZ = z;
      this.func_70536_a(0);
      this.func_70105_a(0.02F, 0.02F);
      this.field_70544_f = this.field_70544_f * (this.field_70146_Z.nextFloat() * 0.6F + 0.5F);
      this.field_70547_e = (int)(20.0 / (Math.random() * 0.8 + 0.2));
      this.direction = this.field_70146_Z.nextInt(2) * 2 - 1;
      this.field_70145_X = true;
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      float f = (this.field_70547_e - this.field_70546_d) / 8.0F * this.direction;
      float f1 = 0.75F;
      this.field_70165_t = this.originX + MathHelper.func_76134_b(f) * f1;
      this.field_70163_u = this.originY + MathHelper.func_76126_a(f * 100.0F) * f1 / 2.0F;
      this.field_70161_v = this.originZ + MathHelper.func_76126_a(f) * f1;
      if (++this.field_70546_d > this.field_70547_e) {
         this.func_70106_y();
      }
   }
}
