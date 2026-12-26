package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.LeashKnotModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de ArrowRendererVine (1.7.10): nós de vinha na ponta; cabo preto/cinza. */
public class ArrowRendererVine extends ArrowRendererGrapplingHook {
   private final ResourceLocation textureKnot = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/vine_knot.png");
   private final LeashKnotModel modelKnot = new LeashKnotModel(LeashKnotModel.createBodyLayer().bakeRoot());

   public ArrowRendererVine() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, true);
      poseStack.pushPose();
      float f = 0.25F;
      poseStack.scale(f, f, f);
      poseStack.translate(0.0F, -1.0F, 0.0F);

      for (int i = 0; i < 2; i++) {
         poseStack.translate(0.0F, -0.5F, 0.0F);
         this.modelKnot.renderToBuffer(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.textureKnot)), packedLight, OverlayTexture.NO_OVERLAY, -1);
      }

      poseStack.popPose();
   }

   @Override
   public void preRender(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      this.renderCable(arrow, poseStack, partialTicks, 3558691, 2702363);
   }
}
