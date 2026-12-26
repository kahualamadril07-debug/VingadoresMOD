package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Random;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;

/**
 * Port fiel de ArrowRendererGlitch (1.7.10): cópias coloridas tremidas da flecha.
 * NOTA (1.21.1): textura/cull desligados no original viram cópias texturizadas
 * fullbright com a cor como tint do ModelPart.
 */
public class ArrowRendererGlitch extends ArrowRenderer {
   private final Random rand = new Random();

   public ArrowRendererGlitch() {
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      if (inQuiver) {
         super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      } else {
         long l = arrow.tickCount;
         this.rand.setSeed(-28964355487L + l * 100000L);
         if (this.rand.nextFloat() < 0.75F) {
            super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
         } else {
            int q = this.rand.nextInt(3) + 2;
            float[][][] afloat = new float[2][q][3];

            for (int i = 0; i < 2; i++) {
               this.rand.setSeed(-28964355487L + (l - i) * 100000L);

               for (int j = 0; j < q; j++) {
                  for (int k = 0; k < 3; k++) {
                     afloat[i][j][k] = this.rand.nextFloat() * 2.0F - 1.0F;
                  }
               }
            }

            float spread = 0.2F;

            for (int i = 0; i < q; i++) {
               float f0 = SHRenderHelper.interpolate(afloat[0][i][0], afloat[1][i][0]);
               float f1 = SHRenderHelper.interpolate(afloat[0][i][1], afloat[1][i][1]);
               float f2 = SHRenderHelper.interpolate(afloat[0][i][2], afloat[1][i][2]);
               poseStack.pushPose();
               poseStack.translate(f0 * spread, 0.0F, f2 * spread);
               int r = (int)(Mth.clamp(0.6F + f0, 0.0F, 1.0F) * 255.0F);
               int g = (int)(Mth.clamp(0.6F + f1, 0.0F, 1.0F) * 255.0F);
               int b = (int)(Mth.clamp(0.6F + f2, 0.0F, 1.0F) * 255.0F);
               int color = -1 & 0xFF000000 | r << 16 | g << 8 | b;
               MODEL.render(poseStack, bufferSource.getBuffer(net.minecraft.client.renderer.RenderType.entityCutoutNoCull(TEXTURE)), 15728880, net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, color);
               poseStack.popPose();
            }
         }
      }
   }
}
