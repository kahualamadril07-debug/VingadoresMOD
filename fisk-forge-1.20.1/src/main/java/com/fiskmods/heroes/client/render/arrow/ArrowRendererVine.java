package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.client.compat.ModelLeashKnot;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererVine extends ArrowRendererGrapplingHook {
   private ResourceLocation textureKnot = new ResourceLocation("fiskheroes", "textures/models/vine_knot.png");
   private ModelLeashKnot modelKnot = new ModelLeashKnot();

   public ArrowRendererVine() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, true);
      mc.getTextureManager().bindTexture(this.textureKnot);
      float f = 0.25F;
      GL11.glScalef(f, f, f);
      GL11.glTranslatef(0.0F, -1.0F, 0.0F);

      for (int i = 0; i < 2; i++) {
         GL11.glTranslatef(0.0F, -0.5F, 0.0F);
         this.modelKnot.render(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
      }
   }

   @Override
   public void preRender(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      this.renderCable(arrow, x, y, z, partialTicks, 3558691, 2702363);
   }
}
