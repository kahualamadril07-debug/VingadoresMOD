package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererGross (1.7.10): 5 olhos de aranha girando na ponta.
 * NOTA: Items.field_151075_bm (SRG) mapeado para SPIDER_EYE por memória
 * (lote item confirma a identificação).
 */
public class ArrowRendererGross extends ArrowRenderer {
   public ArrowRendererGross() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.21F;
         poseStack.pushPose();
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));

         for (int i = 0; i < 5; i++) {
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(i * i * 137)));
            poseStack.scale(1.0F, 1.0F, 1.5F);
            poseStack.translate(0.1125F, 0.4F - i * 0.06F, 0.01F);
            poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
            poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
            poseStack.scale(scale, scale, scale);
            renderItem(new ItemStack(Items.SPIDER_EYE), poseStack, bufferSource, packedLight);
            poseStack.popPose();
         }

         poseStack.popPose();
      }
   }
}
