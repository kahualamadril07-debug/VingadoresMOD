package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.model.item.ModelSmokePellet;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererSmokeBomb (1.7.10): pelotas de fumaça na ponta. */
public class ArrowRendererSmokeBomb extends ArrowRenderer {
   private final ResourceLocation texturePellet = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/smoke_pellet.png");
   private final ModelSmokePellet modelPellet = new ModelSmokePellet(ModelSmokePellet.createBodyLayer().bakeRoot());

   public ArrowRendererSmokeBomb() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, true);
      poseStack.pushPose();
      float f = 0.25F;
      poseStack.scale(f, f, f);
      poseStack.translate(0.0F, -0.8F, 0.0F);
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(90.0F)));
      poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90.0F)));
      this.modelPellet.render(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(this.texturePellet)), packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1);
      poseStack.popPose();
   }
}
