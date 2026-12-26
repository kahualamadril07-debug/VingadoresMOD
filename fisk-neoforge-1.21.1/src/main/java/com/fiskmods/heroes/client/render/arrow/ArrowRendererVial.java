package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.item.ItemTrickArrow;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.component.DataComponents;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.PotionContents;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererVial (1.7.10): vial de poção na ponta.
 * NOTA (1.21.1/lote item): o damage-meta (splash 8192) não existe — a poção
 * embutida é copiada como está; a cor vem do PotionContents e os dois
 * passes do original (tintado e normal) viram o mesmo renderStatic.
 */
public class ArrowRendererVial extends ArrowRenderer {
   public ArrowRendererVial() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      ItemStack potion = ItemTrickArrow.getItem(arrow.getArrowItem());
      if (potion != null && !inQuiver) {
         float scale = 0.3F;
         potion = potion.copy();
         poseStack.pushPose();
         poseStack.scale(scale, scale, scale);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.translate(0.58F, -2.3F, 0.035F);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         PotionContents contents = potion.get(DataComponents.POTION_CONTENTS);
         int rgb = contents != null ? contents.getColor() : -1;
         float r = (rgb >> 16 & 0xFF) / 255.0F;
         float g = (rgb >> 8 & 0xFF) / 255.0F;
         float b = (rgb & 0xFF) / 255.0F;
         RenderSystem.setShaderColor(r, g, b, 1.0F);
         renderItem(potion, poseStack, bufferSource, packedLight);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         renderItem(potion, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
