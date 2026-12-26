package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererCactus (1.7.10): 2 cactos na ponta. */
public class ArrowRendererCactus extends ArrowRenderer {
   public ArrowRendererCactus() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         poseStack.pushPose();
         float f = 0.2F;
         poseStack.scale(f, f, f);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI));
         poseStack.translate(0.0F, 1.4F, 0.0F);

         for (int i = 0; i < 2; i++) {
            poseStack.translate(0.0F, 1.0F, 0.0F);
            renderItem(new ItemStack(Blocks.CACTUS), poseStack, bufferSource, packedLight);
         }

         poseStack.popPose();
      }
   }
}
