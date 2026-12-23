package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import java.util.Random;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererTriple extends ArrowRenderer {
   public final ArrowType tripleType;

   public ArrowRendererTriple(ArrowType triple) {
      this.tripleType = triple;
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      ArrowRenderer renderer = ArrowRenderer.get(this.tripleType);
      if (renderer != null) {
         if (!inQuiver) {
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.01F, 0.0F, 0.0F);
            renderer.render(arrow, x, y, z, partialTicks, inQuiver);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.03F, 0.0F, 0.0F);
            GL11.glRotatef(3.5F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(2.0F, 1.0F, 0.0F, 0.0F);
            renderer.render(arrow, x, y, z, partialTicks, inQuiver);
            GL11.glPopMatrix();
            GL11.glTranslatef(-0.03F, 0.0F, 0.0F);
            GL11.glRotatef(-3.5F, 0.0F, 0.0F, 1.0F);
            GL11.glRotatef(-2.0F, 1.0F, 0.0F, 0.0F);
            renderer.render(arrow, x, y, z, partialTicks, inQuiver);
            GL11.glPopMatrix();
         } else {
            for (int l = 0; l < 3; l++) {
               GL11.glPushMatrix();
               Random random = new Random((l + 1) * 1000000000);
               GL11.glTranslatef((random.nextFloat() / 10.0F - 0.05F) * 0.5F, 0.0F, (random.nextFloat() / 10.0F - 0.05F) * 0.5F);
               renderer.render(arrow, x, y, z, partialTicks, false);
               GL11.glPopMatrix();
            }
         }
      }
   }
}
