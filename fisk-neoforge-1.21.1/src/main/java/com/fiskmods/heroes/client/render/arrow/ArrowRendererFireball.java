package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.render.entity.projectile.RenderFireBlast;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Port fiel de ArrowRendererFireball (1.7.10): bola de fogo na ponta. */
public class ArrowRendererFireball extends ArrowRendererItemBall {
   public ArrowRendererFireball() {
      super(new ItemStack(Items.FIRE_CHARGE));
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      if (!inQuiver) {
         poseStack.pushPose();
         poseStack.translate(0.0F, -0.65F, 0.0F);
         RenderFireBlast.render(poseStack, bufferSource, 0.2F, arrow.tickCount + partialTicks);
         poseStack.popPose();
      }
   }
}
