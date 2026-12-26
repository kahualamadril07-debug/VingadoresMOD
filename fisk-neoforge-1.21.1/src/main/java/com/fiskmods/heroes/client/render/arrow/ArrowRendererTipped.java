package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de ArrowRendererTipped (1.7.10): ponta de flecha tintada (vibranium/tutridium/blaze). */
public class ArrowRendererTipped extends ArrowRenderer {
   public final ResourceLocation texture;
   public final boolean hasGlow;

   public ArrowRendererTipped(String domain, String path, boolean glow) {
      this.texture = ResourceLocation.fromNamespaceAndPath(domain, path);
      this.hasGlow = glow;
   }

   public ArrowRendererTipped(String key, boolean glow) {
      this("fiskheroes", String.format("textures/models/arrow_head_%s.png", key), glow);
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.visible = false;
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      MODEL.arrowHeadBase.visible = true;
      // fiel: setLighting(15728880) quando hasGlow (fullbright da ponta)
      int light = this.hasGlow ? 15728880 : packedLight;
      MODEL.renderHead(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(this.texture)), light, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1);
   }
}
