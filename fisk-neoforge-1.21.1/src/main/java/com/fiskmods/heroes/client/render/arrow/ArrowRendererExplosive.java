package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererExplosive (1.7.10): 3 TNTs na ponta. */
public class ArrowRendererExplosive extends ArrowRenderer {
   public ArrowRendererExplosive() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      float f = 0.1F;
      poseStack.pushPose();
      poseStack.scale(f, f, f);
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(90.0F)));

      for (int i = 0; i < 3; i++) {
         poseStack.translate(-1.0F, 0.0F, 0.0F);
         renderItem(new ItemStack(Blocks.TNT), poseStack, bufferSource, packedLight);
      }

      poseStack.popPose();
   }
}
