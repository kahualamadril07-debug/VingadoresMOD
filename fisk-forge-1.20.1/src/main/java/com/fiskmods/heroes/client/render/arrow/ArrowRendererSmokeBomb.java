package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelSmokePellet;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class ArrowRendererSmokeBomb extends ArrowRenderer {
   private ResourceLocation texturePellet = new ResourceLocation("fiskheroes", "textures/models/smoke_pellet.png");
   private ModelSmokePellet modelPellet = new ModelSmokePellet();

   public ArrowRendererSmokeBomb() {
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      super.render(arrow, x, y, z, partialTicks, true);
      float f = 0.25F;
      GL11.glScalef(f, f, f);
      GL11.glTranslatef(0.0F, -0.8F, 0.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      mc.getTextureManager().bindTexture(this.texturePellet);
      this.modelPellet.render();
   }
}
