package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

/**
 * Port fiel de RenderSuitDatabase (1.7.10): cone de luz do banco de trajes.
 * NOTA (1.21.1): Tessellator/imediato vira BufferBuilder POSITION_COLOR
 * relativo a origem do bloco (padrao RenderGrappleRope da F4j).
 */
public class RenderSuitDatabase extends BlockEntityRenderer<TileEntitySuitDatabase> {
   public RenderSuitDatabase(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntitySuitDatabase tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      float f = SHRenderHelper.interpolate(tile.openTimer, tile.prevOpenTimer);
      if (f > 0.0F) {
         f = FiskMath.curve(f);
         float min = 0.1875F;
         float max = FiskMath.lerp(0.5F, -0.375F, f);
         float h = f * 0.75F;
         int c = 6340607;
         int alphaMin = 0;
         int alphaMax = Math.round(96.0F * f);
         int r = (c >> 16 & 0xFF);
         int g = (c >> 8 & 0xFF);
         int b = (c & 0xFF);
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         RenderSystem.depthMask(false);
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
         v(buffer, poseStack, r, g, b, alphaMin, max, 1.0F + h, max);
         v(buffer, poseStack, r, g, b, alphaMin, 1.0F - max, 1.0F + h, max);
         v(buffer, poseStack, r, g, b, alphaMax, 1.0F - min, 1.0F, min);
         v(buffer, poseStack, r, g, b, alphaMax, min, 1.0F, min);
         v(buffer, poseStack, r, g, b, alphaMax, 1.0F - min, 1.0F, 1.0F - min);
         v(buffer, poseStack, r, g, b, alphaMin, 1.0F - max, 1.0F + h, 1.0F - max);
         v(buffer, poseStack, r, g, b, alphaMin, max, 1.0F + h, 1.0F - max);
         v(buffer, poseStack, r, g, b, alphaMax, min, 1.0F, 1.0F - min);
         v(buffer, poseStack, r, g, b, alphaMax, min, 1.0F, min);
         v(buffer, poseStack, r, g, b, alphaMin, max, 1.0F + h, 1.0F - max);
         v(buffer, poseStack, r, g, b, alphaMin, max, 1.0F + h, max);
         v(buffer, poseStack, r, g, b, alphaMax, min, 1.0F, min);
         v(buffer, poseStack, r, g, b, alphaMin, 1.0F - max, 1.0F + h, max);
         v(buffer, poseStack, r, g, b, alphaMin, 1.0F - max, 1.0F + h, 1.0F - max);
         v(buffer, poseStack, r, g, b, alphaMax, 1.0F - min, 1.0F, 1.0F - min);
         v(buffer, poseStack, r, g, b, alphaMax, 1.0F - min, 1.0F, min);
         BufferUploader.drawWithShader(buffer.build());
         RenderSystem.depthMask(true);
         RenderSystem.enableCull();
         RenderSystem.disableBlend();
      }
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, int r, int g, int b, int alpha, float x, float y, float z) {
      buffer.addVertex(poseStack.last().pose(), x, y, z).setColor(r, g, b, alpha);
   }
}
