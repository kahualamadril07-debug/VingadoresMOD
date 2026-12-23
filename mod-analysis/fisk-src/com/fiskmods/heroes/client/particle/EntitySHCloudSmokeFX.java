package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.client.pack.json.cloud.ParticleColor;
import com.fiskmods.heroes.client.pack.json.cloud.ParticleColors;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.util.FiskMath;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class EntitySHCloudSmokeFX extends EntitySHSmokeFX {
   protected ParticleColors colors;

   public EntitySHCloudSmokeFX(World world, ParticleColor[] color, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z, motionX, motionY, motionZ);
      this.field_70544_f = this.field_70146_Z.nextFloat() * 4.0F + 2.0F;
      this.field_70547_e = (int)(14.0 / (this.field_70146_Z.nextFloat() * 0.5 + 0.5)) + 2;
      this.colors = new ParticleColors(color, this.field_70146_Z);
      this.field_70145_X = false;
   }

   @Override
   public void func_70071_h_() {
      this.field_70169_q = this.field_70165_t;
      this.field_70167_r = this.field_70163_u;
      this.field_70166_s = this.field_70161_v;
      if (++this.field_70546_d > this.field_70547_e) {
         this.func_70106_y();
      }

      float f = (this.field_70546_d + ClientRenderHandler.renderTick) / this.field_70547_e;
      f = FiskMath.curveCrests(f * 2.0F);
      this.field_70552_h = this.colors.red(f);
      this.field_70553_i = this.colors.green(f);
      this.field_70551_j = this.colors.blue(f);
      this.func_70536_a(7 - this.field_70546_d * 8 / this.field_70547_e);
      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
      double d = 0.9;
      this.field_70159_w *= d;
      this.field_70181_x *= d;
      this.field_70179_y *= d;
      if (this.field_70122_E) {
         this.field_70159_w *= 0.7;
         this.field_70179_y *= 0.7;
      }
   }
}
