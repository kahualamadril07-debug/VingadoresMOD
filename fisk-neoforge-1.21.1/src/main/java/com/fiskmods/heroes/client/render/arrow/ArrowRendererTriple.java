package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererTriple (1.7.10): desenha o tipo delegado 3x espalhado. */
public class ArrowRendererTriple extends ArrowRenderer {
   public final ArrowType tripleType;

   public ArrowRendererTriple(ArrowType triple) {
      this.tripleType = triple;
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      ArrowRenderer renderer = ArrowRenderer.get(this.tripleType);
      if (renderer != null) {
         if (!inQuiver) {
            poseStack.pushPose();
            poseStack.translate(-0.01F, 0.0F, 0.0F);
            renderer.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
            poseStack.pushPose();
            poseStack.translate(0.03F, 0.0F, 0.0F);
            poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(3.5F)));
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(2.0F)));
            renderer.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
            poseStack.popPose();
            poseStack.translate(-0.03F, 0.0F, 0.0F);
            poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-3.5F)));
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(-2.0F)));
            renderer.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
            poseStack.popPose();
         } else {
            for (int l = 0; l < 3; l++) {
               poseStack.pushPose();
               Random rand = new Random((l + 1) * 1000000000);
               poseStack.translate((rand.nextFloat() / 10.0F - 0.05F) * 0.5F, 0.0F, (rand.nextFloat() / 10.0F - 0.05F) * 0.5F);
               renderer.render(arrow, poseStack, bufferSource, packedLight, partialTicks, false);
               poseStack.popPose();
            }
         }
      }
   }
}
