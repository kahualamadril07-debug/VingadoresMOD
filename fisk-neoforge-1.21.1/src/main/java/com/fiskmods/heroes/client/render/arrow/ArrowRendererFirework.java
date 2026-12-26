package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/** Port fiel de ArrowRendererFirework (1.7.10): foguete na ponta. */
public class ArrowRendererFirework extends ArrowRenderer {
   public ArrowRendererFirework() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         float scale = 0.4F;
         poseStack.pushPose();
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.PI));
         poseStack.translate(0.23F, 0.5F, 0.0125F);
         poseStack.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(-335.0F)));
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-50.0F)));
         poseStack.scale(scale, scale, scale);
         renderItem(new ItemStack(Items.FIREWORK_ROCKET), poseStack, bufferSource, packedLight);
         poseStack.popPose();
      }
   }
}
