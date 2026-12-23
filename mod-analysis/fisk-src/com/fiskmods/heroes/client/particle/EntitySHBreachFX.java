package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.Vec3Container;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHBreachFX extends EntityFX {
   private Vec3Container origin;
   private ParticleColors colors;
   private double destX;
   private double destY;
   private double destZ;
   private float originScale;

   public EntitySHBreachFX(World world, Vec3Container vec, ParticleColor[] color, double dx, double dy, double dz, float scale) {
      super(world, vec.getX(), vec.getY(), vec.getZ(), 0.0, 0.0, 0.0);
      this.field_70547_e = 12;
      this.field_70145_X = true;
      this.origin = vec;
      this.field_70169_q = this.origin.getX();
      this.field_70167_r = this.origin.getY();
      this.field_70166_s = this.origin.getZ();
      this.destX = dx + this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 0.3;
      this.destY = dy + this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 0.3;
      this.destZ = dz + this.field_70146_Z.nextFloat() * this.field_70146_Z.nextFloat() * 0.3;
      this.colors = new ParticleColors(color, this.field_70146_Z);
      this.originScale = scale;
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
      float f = (float)this.field_70546_d / this.field_70547_e;
      f = FiskMath.curveCrests(f * 2.0F);
      this.field_70165_t = this.origin.getX() + this.destX * f;
      this.field_70163_u = this.origin.getY() + this.destY * f;
      this.field_70161_v = this.origin.getZ() + this.destZ * f;
      this.field_70544_f = this.originScale * f * 3.0F;
      this.field_70552_h = this.colors.red(f);
      this.field_70553_i = this.colors.green(f);
      this.field_70551_j = this.colors.blue(f);
      this.func_70536_a(Math.round(4.0F + 3.0F * f));
      if (++this.field_70546_d > this.field_70547_e + 1) {
         this.func_70106_y();
      }
   }
}
