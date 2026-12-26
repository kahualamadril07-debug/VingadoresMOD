package com.fiskmods.heroes.client.render.arrow;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.joml.Quaternionf;

/**
 * Port fiel de ArrowRendererTorch (1.7.10): tocha na ponta (apagada na Lua).
 * NOTA (1.21.1/fase 7): o dimensionId da Lua vira checagem pelo caminho da
 * dimensão (registro de dimensão na fase 7); RenderBlocks vira item do bloco.
 */
public class ArrowRendererTorch extends ArrowRenderer {
   private final Block blockType;

   public ArrowRendererTorch(Block block) {
      this.blockType = block;
   }

   @Override
   public void render(EntityTrickArrow arrow, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTicks, boolean inQuiver) {
      MODEL.arrowHeadBase.visible = false;
      super.render(arrow, poseStack, bufferSource, packedLight, partialTicks, inQuiver);
      MODEL.arrowHeadBase.visible = true;
      poseStack.pushPose();
      float f = 0.6F;
      poseStack.scale(f, f, f);
      poseStack.mulPose(new Quaternionf().rotateZ((float)Math.PI));
      poseStack.translate(0.0F, 1.0F, 0.0F);
      boolean moon = arrow.level().dimension().location().getPath().contains("moon");
      Block block = this.blockType == Blocks.TORCH && moon ? ModBlocks.torchUnlit : this.blockType;
      renderItem(new ItemStack(block), poseStack, bufferSource, packedLight);
      poseStack.popPose();
   }
}
