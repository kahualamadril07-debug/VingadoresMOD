package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;

public class EntitySHQuantumParticleFX extends EntityFX {
   public EntitySHQuantumParticleFX(World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70159_w = this.field_70159_w * 0.01 + motionX;
      this.field_70181_x = this.field_70181_x * 0.01 + motionY;
      this.field_70179_y = this.field_70179_y * 0.01 + motionZ;
      this.field_70552_h = 0.2F + this.field_70146_Z.nextFloat() * 0.6F;
      this.field_70553_i = 0.7F;
      this.field_70551_j = 0.3F;
      this.field_70544_f = (this.field_70146_Z.nextFloat() * 0.2F + 0.8F) * 4.0F;
      this.field_70547_e = (int)(20.0F / (this.field_70146_Z.nextFloat() * 0.9F + 0.1F));
      this.field_82339_as = 0.5F;
      this.field_70145_X = true;
      this.func_70536_a(this.field_70146_Z.nextInt(2));
      this.field_70169_q = x;
      this.field_70167_r = y;
      this.field_70166_s = z;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.field_82339_as = 0.8F * FiskMath.animate(this.field_70546_d + partialTicks, this.field_70547_e, 0.0F, 4.0F, 4.0F);
      super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }
}
