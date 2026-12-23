package com.fiskmods.heroes.client.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class EntitySHDwarfStarEnergyFX extends EntityFX {
   public EntitySHDwarfStarEnergyFX(World world, double x, double y, double z, double motX, double motY, double motZ) {
      super(world, x, y, z, motX, motY, motZ);
      this.field_70159_w = motX;
      this.field_70181_x = motY;
      this.field_70179_y = motZ;
      float f = 0.7F + 0.3F * this.field_70146_Z.nextFloat();
      this.field_70552_h = this.field_70553_i = 0.4F * f;
      this.field_70551_j = f;
      this.func_70536_a(7);
      this.field_70544_f = this.field_70544_f * (1.5F + this.field_70146_Z.nextFloat() * 0.6F);
      this.field_70547_e = (int)(5.0 / (this.field_70146_Z.nextFloat() * 0.5F + 0.7F));
      this.field_70545_g = 0.0F;
      this.field_70145_X = false;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float rx, float rz, float ryz, float rxy, float rxz) {
      tessellator.func_78381_a();
      GL11.glBlendFunc(770, 32772);
      tessellator.func_78382_b();
      tessellator.func_78380_c(this.func_70070_b(partialTicks));
      float f0 = this.field_70544_f;
      float f1 = this.field_82339_as;
      float f = (this.field_70546_d - 1 + partialTicks) / this.field_70547_e;
      this.field_70544_f *= 1.0F + 2.0F * f;
      this.field_82339_as = Math.min(2.0F - 2.0F * f, 1.0F);
      super.func_70539_a(tessellator, partialTicks, rx, rz, ryz, rxy, rxz);
      this.field_70544_f = f0;
      this.field_82339_as = f1;
      tessellator.func_78381_a();
      GL11.glBlendFunc(770, 771);
      tessellator.func_78382_b();
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }

   public void func_70071_h_() {
      this.func_70536_a(7 - this.field_70546_d * 7 / this.field_70547_e);
      this.field_82339_as = this.field_82339_as + (this.field_70146_Z.nextFloat() * 2.0F - 1.0F) / 20.0F;
      if (this.field_70146_Z.nextFloat() < 0.03F) {
         float f = 0.9F;
         float f1 = 0.15F;
         double mx = this.field_70159_w * f + (this.field_70146_Z.nextFloat() - 0.5F) * f1;
         double my = this.field_70181_x * f + (this.field_70146_Z.nextFloat() - 0.5F) * f1 - 0.2;
         double mz = this.field_70179_y * f + (this.field_70146_Z.nextFloat() - 0.5F) * f1;
         EntitySHDwarfStarEnergyFX particle = new EntitySHDwarfStarEnergyFX(
            this.field_70170_p, this.field_70165_t, this.field_70163_u, this.field_70161_v, mx, my, mz
         );
         particle.field_82339_as = this.field_82339_as * 0.6F;
         particle.field_70544_f = this.field_70544_f * 0.8F;
         SHParticlesClient.spawnParticleClient(particle);
      }

      if (this.field_70146_Z.nextFloat() < 0.01F) {
         this.field_70170_p.func_72869_a("explode", this.field_70165_t, this.field_70163_u, this.field_70161_v, 0.0, 0.0, 0.0);
      }

      float f = 0.75F;
      this.field_70159_w *= f;
      this.field_70181_x *= f;
      this.field_70179_y *= f;
      super.func_70071_h_();
   }
}
