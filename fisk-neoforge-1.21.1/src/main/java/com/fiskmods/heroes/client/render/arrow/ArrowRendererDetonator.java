package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.client.render.entity.projectile.RenderGrapplingHook;
import com.fiskmods.heroes.common.entity.arrow.EntityDetonatorArrow;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

/** Port fiel de ArrowRendererDetonator (1.7.10): gancho detonador na ponta. */
public class ArrowRendererDetonator extends ArrowRendererExplosive {
   public ArrowRendererDetonator() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.visible = false;
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      MODEL.arrowHeadBase.visible = true;
      poseStack.pushPose();
      float scale = 0.75F;
      poseStack.scale(scale, scale, scale);
      poseStack.translate(0.0F, -1.0F, 0.0F);
      if (!inQuiver) {
         float f = 1.0F;
         if (arrow instanceof EntityDetonatorArrow detonator) {
            f = SHRenderHelper.interpolate(detonator.grappleTimer, detonator.prevGrappleTimer);
         }

         RenderGrapplingHook.MODEL.render(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(RenderGrapplingHook.TEXTURE)), packedLight, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, -1, f);
      }
      poseStack.popPose();
   }
}
