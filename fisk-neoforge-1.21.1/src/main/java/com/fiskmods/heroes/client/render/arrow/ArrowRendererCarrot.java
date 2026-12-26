package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererCarrot (1.7.10): cenoura na ponta. */
public class ArrowRendererCarrot extends ArrowRenderer {
   public ArrowRendererCarrot() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.3F;
         poseStack.pushPose();
         poseStack.translate(-0.03F, -0.8F, -0.013F);
         poseStack.scale(scale, scale, scale);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(205.0F)));
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         renderItem(new ItemStack(Items.CARROT), poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
