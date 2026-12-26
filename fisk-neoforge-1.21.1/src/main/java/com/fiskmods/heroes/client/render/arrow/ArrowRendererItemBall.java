package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ArrowRendererItemBall (1.7.10): flecha com item na ponta. */
public class ArrowRendererItemBall extends ArrowRenderer {
   public final ItemStack itemType;

   public ArrowRendererItemBall(ItemStack stack) {
      this.itemType = stack;
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.21F;
         poseStack.pushPose();
         poseStack.mulPose(new org.joml.Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new org.joml.Quaternionf().rotateY((float)Math.PI));
         poseStack.translate(0.1125F, 0.59F, 0.01F);
         poseStack.mulPose(new org.joml.Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
         poseStack.mulPose(new org.joml.Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         poseStack.scale(scale, scale, scale);
         renderItem(this.itemType, poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
