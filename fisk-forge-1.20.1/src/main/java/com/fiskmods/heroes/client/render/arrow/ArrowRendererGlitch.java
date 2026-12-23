package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import java.util.Random;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererGlitch extends ArrowRenderer {
   private Random random = new Random();

   public ArrowRendererGlitch() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      if (inQuiver) {
         super.render(arrow, x, y, z, partialTicks, inQuiver);
      } else {
         long l = arrow.tickCount;
         this.random.setSeed(-28964355487L + l * 100000L);
         if (this.random.nextFloat() < 0.75F) {
            super.render(arrow, x, y, z, partialTicks, inQuiver);
         } else {
            int q = this.random.nextInt(3) + 2;
            float[][][] afloat = new float[2][q][3];

            for (int i = 0; i < 2; i++) {
               this.random.setSeed(-28964355487L + (l - i) * 100000L);

               for (int j = 0; j < q; j++) {
                  for (int k = 0; k < 3; k++) {
                     afloat[i][j][k] = this.random.nextFloat() * 2.0F - 1.0F;
                  }
               }
            }

            float spread = 0.2F;
            GL11.glDisable(2896);
            GL11.glDisable(3553);

            for (int i = 0; i < q; i++) {
               float f0 = SHRenderHelper.interpolate(afloat[0][i][0], afloat[1][i][0]);
               float f1 = SHRenderHelper.interpolate(afloat[0][i][1], afloat[1][i][1]);
               float f2 = SHRenderHelper.interpolate(afloat[0][i][2], afloat[1][i][2]);
               GL11.glPushMatrix();
               GL11.glTranslatef(f0 * spread, 0.0F, f2 * spread);
               GL11.glColor4f(0.6F + f0, 0.6F + f1, 0.6F + f2, 1.0F);
               MODEL.render(0.0625F);
               GL11.glPopMatrix();
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }
      }
   }
}
