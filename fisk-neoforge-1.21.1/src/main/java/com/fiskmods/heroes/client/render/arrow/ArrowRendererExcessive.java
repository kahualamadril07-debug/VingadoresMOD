package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererExcessive (1.7.10): espada na ponta.
 * NOTA: Items.field_151010_B (SRG) mapeado para IRON_SWORD por memória
 * (lote item confirma a identificação).
 */
public class ArrowRendererExcessive extends ArrowRenderer {
   public ArrowRendererExcessive() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.5F;
         poseStack.pushPose();
         poseStack.translate(0.0625F, 0.55F, 0.0125F);
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));
         poseStack.translate(0.1125F, 0.59F, 0.01F);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-380.0F)));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         poseStack.scale(scale, scale, scale);
         renderItem(new ItemStack(Items.IRON_SWORD), poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
