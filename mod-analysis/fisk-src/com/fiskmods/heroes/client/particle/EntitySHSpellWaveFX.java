package com.fiskmods.heroes.client.particle;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class EntitySHSpellWaveFX extends EntityFX {
   public EntitySHSpellWaveFX(World world, double x, double y, double z, Vec3 motion, float[] color) {
      super(world, x, y, z, 0.0, 0.0, 0.0);
      this.field_70159_w = motion.field_72450_a * 1.5;
      this.field_70181_x = motion.field_72448_b * 1.5;
      this.field_70179_y = motion.field_72449_c * 1.5;
      this.field_70552_h = color[0];
      this.field_70553_i = color[1];
      this.field_70551_j = color[2];
      this.field_70547_e = 30;
      this.field_70145_X = true;
   }

   public void func_70539_a(Tessellator tessellator, float partialTicks, float f, float f1, float f2, float f3, float f4) {
      float x = (float)(this.field_70169_q + (this.field_70165_t - this.field_70169_q) * partialTicks - field_70556_an);
      float y = (float)(this.field_70167_r + (this.field_70163_u - this.field_70167_r) * partialTicks - field_70554_ao);
      float z = (float)(this.field_70166_s + (this.field_70161_v - this.field_70166_s) * partialTicks - field_70555_ap);
      float f5 = (this.field_70546_d + partialTicks) / this.field_70547_e;
      float opacity = 0.4F * FiskMath.curve(1.0F - f5);
      float radius = f5 + f5 * (1.0F + f5) * 10.0F;
      float radius1 = f5 + f5 * (1.0F + f5) * 5.0F;
      float corners = 36.0F;
      tessellator.func_78381_a();
      tessellator.func_78382_b();
      float[] pr = new float[]{0.0F, 0.0F};
      float[] pr1 = new float[]{0.0F, 0.0F};

      for (int i = 0; i <= corners; i++) {
         float rot = -((float)Math.toRadians(360.0F / corners * i));
         float[] r = new float[]{radius * MathHelper.func_76134_b(rot), radius * -MathHelper.func_76126_a(rot)};
         float[] r1 = new float[]{radius1 * MathHelper.func_76134_b(rot), radius1 * -MathHelper.func_76126_a(rot)};
         tessellator.func_78369_a(this.field_70552_h, this.field_70553_i, this.field_70551_j, 0.0F);
         tessellator.func_78377_a(r1[0], r1[1], 0.0);
         tessellator.func_78369_a(this.field_70552_h, this.field_70553_i, this.field_70551_j, opacity);
         tessellator.func_78377_a(r[0], r[1], 0.0);
         tessellator.func_78377_a(pr[0], pr[1], 0.0);
         tessellator.func_78369_a(this.field_70552_h, this.field_70553_i, this.field_70551_j, 0.0F);
         tessellator.func_78377_a(pr1[0], pr1[1], 0.0);
         pr = r;
         pr1 = r1;
      }

      GL11.glPushMatrix();
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 32772);
      GL11.glTranslatef(x, y + this.field_70131_O / 2.0F, z);
      SHRenderHelper.faceVec(
         Vec3.func_72443_a(this.field_70142_S, this.field_70137_T, this.field_70136_U),
         Vec3.func_72443_a(this.field_70165_t, this.field_70163_u, this.field_70161_v)
      );
      SHRenderHelper.setLighting(15728880);
      tessellator.func_78381_a();
      SHRenderHelper.resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glEnable(3553);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      tessellator.func_78382_b();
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
      if (++this.field_70546_d >= this.field_70547_e) {
         this.func_70106_y();
      }

      this.func_70091_d(this.field_70159_w, this.field_70181_x, this.field_70179_y);
   }
}
