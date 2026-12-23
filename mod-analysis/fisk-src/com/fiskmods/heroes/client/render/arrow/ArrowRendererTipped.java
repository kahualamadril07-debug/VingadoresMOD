package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.util.ResourceLocation;

public class ArrowRendererTipped extends ArrowRenderer {
   public final ResourceLocation texture;
   public final boolean hasGlow;

   public ArrowRendererTipped(String domain, String path, boolean glow) {
      this.texture = new ResourceLocation(domain, path);
      this.hasGlow = glow;
   }

   public ArrowRendererTipped(String key, boolean glow) {
      this("fiskheroes", String.format("textures/models/arrow_head_%s.png", key), glow);
   }

   @Override
   public void render(EntityTrickArrow arrow, double x, double y, double z, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.field_78806_j = false;
      super.render(arrow, x, y, z, partialTicks, inQuiver);
      MODEL.arrowHeadBase.field_78806_j = true;
      mc.func_110434_K().func_110577_a(this.texture);
      if (this.hasGlow) {
         SHRenderHelper.setLighting(15728880);
         MODEL.renderHead(0.0625F);
         SHRenderHelper.resetLighting();
      } else {
         MODEL.renderHead(0.0625F);
      }
   }
}
