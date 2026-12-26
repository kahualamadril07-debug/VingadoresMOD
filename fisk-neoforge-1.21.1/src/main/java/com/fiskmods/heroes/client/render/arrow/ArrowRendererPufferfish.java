package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererPufferfish (1.7.10): baiacu (peixe meta 3) na ponta. */
public class ArrowRendererPufferfish extends ArrowRenderer {
   public final boolean isExplosive;

   public ArrowRendererPufferfish(boolean explosive) {
      this.isExplosive = explosive;
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.21F;
         poseStack.pushPose();
         poseStack.scale(1.0F, 1.0F, 2.0F);
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));
         poseStack.translate(0.1125F, 0.59F, 0.01F);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         poseStack.scale(scale, scale, scale);
         renderItem(new ItemStack(Items.PUFFERFISH), poseStack, bufferSource, packedLight);
         poseStack.popPose();
         if (this.isExplosive) {
            scale = 0.1F;
            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(90.0F)));

            for (int i = 0; i < 3; i++) {
               poseStack.translate(-1.0F, 0.0F, 0.0F);
               renderItem(new ItemStack(Blocks.TNT), poseStack, bufferSource, packedLight);
            }

            poseStack.popPose();
         }
      }
   }
}
