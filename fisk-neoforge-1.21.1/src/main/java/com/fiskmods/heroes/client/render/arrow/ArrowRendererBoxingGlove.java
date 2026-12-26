package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelBoxingGlove;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererBoxingGlove (1.7.10): luva de boxe na ponta. */
public class ArrowRendererBoxingGlove extends ArrowRenderer {
   protected ModelBoxingGlove model = new ModelBoxingGlove(ModelBoxingGlove.createBodyLayer().bakeRoot());

   public ArrowRendererBoxingGlove() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.75F;
         poseStack.pushPose();
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(90.0F)));
         poseStack.scale(scale, scale, scale);
         poseStack.translate(0.0F, -0.5F, 0.0F);
         this.model.render(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE)), packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1);
         poseStack.popPose();
      }
   }
}
