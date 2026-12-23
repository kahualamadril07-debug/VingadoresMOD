package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHTelekinesisFX extends EntityFX {
   private final ParticleColors colors;
   private final Entity origin;
   private final Vec3 rotation;
   private final Vec3 direction;

   public EntitySHTelekinesisFX(World world, Entity entity, ParticleColor[] color, Vec3 vec3, Vec3 vec31) {
      super(world, entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, 0.0, 0.0, 0.0);
      this.origin = entity;
      this.rotation = vec3;
      this.direction = vec31;
      this.colors = new ParticleColors(color, this.field_70146_Z);
      this.func_70105_a(0.05F, 0.05F);
      this.field_70544_f = this.field_70544_f * (0.8F + this.field_70146_Z.nextFloat() * 0.2F);
      this.field_70547_e = (int)(6.0 / (Math.random() * 0.4 + 0.6));
      this.field_70145_X = true;
      this.func_70071_h_();
      this.field_70546_d--;
   }

   public int func_70070_b(float partialTicks) {
      return 15728880;
   }

   public float func_70013_c(float partialTicks) {
      return 1.0F;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      this.field_82339_as = 0.8F - (this.field_70546_d + ClientRenderHandler.renderTick) / this.field_70547_e * 0.6F;
      super.func_70539_a(tessellator, partialTicks, f, f1, f2, f3, f4);
   }

   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      float f5 = (this.field_70546_d + ClientRenderHandler.renderTick) / 20.0F;
      double x = this.origin.field_70165_t;
      double y = this.origin.field_70121_D.field_72338_b + this.origin.field_70131_O / 2.0F;
      double z = this.origin.field_70161_v;
      float f7 = 0.4F;
      this.rotation.func_72440_a((float)(this.direction.field_72450_a * f7));
      this.rotation.func_72442_b((float)(this.direction.field_72448_b * f7));
      this.rotation.func_72446_c((float)(this.direction.field_72449_c * f7));
      float f6 = 2.5F;
      x += this.rotation.field_72450_a * this.origin.field_70130_N / 2.0 * f6;
      y += this.rotation.field_72448_b * this.origin.field_70131_O / 2.0 * f6 * 0.6F;
      z += this.rotation.field_72449_c * this.origin.field_70130_N / 2.0 * f6;
      this.field_70165_t = x;
      this.field_70163_u = y;
      this.field_70161_v = z;
      float f = (float)this.field_70546_d / this.field_70547_e;
      f = FiskMath.curveCrests(f * 2.0F);
      this.field_70552_h = this.colors.red(f);
      this.field_70553_i = this.colors.green(f);
      this.field_70551_j = this.colors.blue(f);
      this.func_70536_a(7 - this.field_70546_d * 8 / this.field_70547_e);
      if (++this.field_70546_d > this.field_70547_e + 1) {
         this.func_70106_y();
      }
   }
}
