package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelBoxingGlove;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererBoxingGlove extends ArrowRenderer {
   protected ModelBoxingGlove model = new ModelBoxingGlove();

   public ArrowRendererBoxingGlove() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.75F;
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glScalef(scale, scale, scale);
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
         this.model.render();
         GL11.glPopMatrix();
      }
   }
}
