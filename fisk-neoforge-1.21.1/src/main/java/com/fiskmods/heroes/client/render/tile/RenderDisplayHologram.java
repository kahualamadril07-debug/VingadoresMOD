package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderDisplayHologram (1.7.10): holograma do jogador fantasma.
 * NOTA (1.21.1): o render do fake player (EntityDisplayHologramClient, RandFunc
 * e planos de corte GL) fica adiado para o lote entity — aqui so os
 * transforms fiéis; o corpo de renderPlayer e vazio ate la.
 */
public class RenderDisplayHologram extends BlockEntityRenderer<TileEntityDisplayHologram> {
   public RenderDisplayHologram(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityDisplayHologram tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      poseStack.pushPose();
      poseStack.translate(0.5F, 1.49F + 0.0625F, 0.5F);
      poseStack.scale(1.0F, -1.0F, -1.0F);

      try {
         float f = SHRenderHelper.interpolate(tile.transitionTimer, tile.prevTransitionTimer);
         if (tile.fakePlayer != null
            && (tile.interferenceTicks > 0 || !tile.isRedstonePowered())
            && (f > 0.0F || FiskServerUtils.nonNull(tile.getItemStacks()) != null)) {
            float yaw = SHRenderHelper.interpolate(tile.fakePlayer.getYRot(), tile.fakePlayer.yRotO);
            poseStack.pushPose();
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(180.0F)));
            poseStack.translate(0.0F, -1.5F, 0.0F);
            poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-tile.rotation - yaw)));
            this.renderPlayer(tile, partialTicks);
            poseStack.popPose();
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      poseStack.popPose();
   }

   // NOTA (lote entity): dispatch do EntityDisplayHologramClient com planos de
   // corte (transicao/interferencia) — sem equivalente no 1.21.1 ate o sistema
   // de fake players ser portado
   private void renderPlayer(TileEntityDisplayHologram tile, float partialTicks) {
   }
}
