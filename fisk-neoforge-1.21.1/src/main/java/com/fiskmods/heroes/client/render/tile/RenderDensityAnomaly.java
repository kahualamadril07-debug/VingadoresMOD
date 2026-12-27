package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderDensityAnomaly (1.7.10): nucleo da anomalia + itens nas faces.
 * NOTA (1.21.1): RenderBlocks vira renderSingleBlock (pass/inset aproximados
 * por transform) e o quad de icone do item (func_78439_a) vira quad com o
 * sprite do modelo; passes/tint por item adiados (lote item).
 */
public class RenderDensityAnomaly implements BlockEntityRenderer<TileEntityDensityAnomaly> {
   public RenderDensityAnomaly(BlockEntityRendererProvider.Context context) {
   }

   @Override
   public void render(TileEntityDensityAnomaly tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      BlockDensityAnomaly.CoreType type = BlockDensityAnomaly.CoreType.get(metadata(tile));
      float f = type == BlockDensityAnomaly.CoreType.WHITE ? Mth.clamp(tile.gravity / 2.0F, 0.0F, 1.0F) * 5.0F / 16.0F : 0.0F;
      poseStack.pushPose();
      if (f > 0.0F) {
         poseStack.translate(f, f, f);
         poseStack.scale(1.0F - f * 2.0F, 1.0F - f * 2.0F, 1.0F - f * 2.0F);
      }

      BlockDensityAnomaly.renderPass = 1;
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(tile.getBlockState(), poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
      BlockDensityAnomaly.renderPass = 0;
      Minecraft.getInstance().getBlockRenderer().renderSingleBlock(tile.getBlockState(), poseStack, bufferSource, packedLight, OverlayTexture.NO_OVERLAY);
      poseStack.popPose();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.disableCull();

      poseStack.pushPose();
      poseStack.translate(0.5F, 0.5F, 0.5F);
      poseStack.scale(1.0F, -1.0F, -1.0F);
      f = 0.5F - f;

      for (Direction dir : Direction.values()) {
         ItemStack stack = tile.getItemStack(dir.ordinal());
         if (stack != null && !stack.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(0.0F, dir.getStepY() != 0 ? f * dir.getStepY() : 0.0F, 0.0F);
            if (dir.getStepY() != 0) {
               poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90 * dir.getStepY())));
            } else {
               poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(90 * new int[]{0, 0, 2, 0, 3, 1}[dir.ordinal()])));
            }

            poseStack.translate(-0.5F, -0.5F, -(dir.getStepY() == 0 ? f : 0.0F));
            renderItemIcon(stack, poseStack, bufferSource);
            poseStack.popPose();
         }
      }

      poseStack.popPose();
      RenderSystem.enableCull();
   }

   // fiel: quad plano do icone do item (func_78439_a) — ver NOTA da classe
   static void renderItemIcon(ItemStack stack, PoseStack poseStack, MultiBufferSource bufferSource) {
      net.minecraft.client.resources.model.BakedModel model = Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack);
      TextureAtlasSprite sprite = model.getParticleIcon();
      // NOTA (1.21.1): LOCATION_ITEMS so existe no 1.21.2+ — atlas de itens via RL explicito
      VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(ResourceLocation.fromNamespaceAndPath("minecraft", "textures/atlas/items.png")));
      float u0 = sprite.getU0();
      float u1 = sprite.getU1();
      float v0 = sprite.getV0();
      float v1 = sprite.getV1();
      consumer.addVertex(poseStack.last().pose(), 0.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u0, v1).setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
      consumer.addVertex(poseStack.last().pose(), 1.0F, 0.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u1, v1).setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
      consumer.addVertex(poseStack.last().pose(), 1.0F, 1.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u1, v0).setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
      consumer.addVertex(poseStack.last().pose(), 0.0F, 1.0F, 0.0F).setColor(255, 255, 255, 255).setUv(u0, v0).setNormal(poseStack.last(), 0.0F, 0.0F, 1.0F);
   }

   // NOTA (1.21.1): metadata 1.7 vira a propriedade FACING do bloco quando
   // existe (0=down,1=up,2=north,3=south,4=west,5=east); blocos sem FACING
   // no port ficam com metadata 0 (lote block completa as propriedades)
   private static int metadata(BlockEntity tile) {
      net.minecraft.world.level.block.state.BlockState state = tile.getBlockState();
      if (state.hasProperty(BlockDensityAnomaly.CORE)) {
         return state.getValue(BlockDensityAnomaly.CORE).ordinal();
      }
      if (state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
         return switch (state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
            case DOWN -> 0;
            case UP -> 1;
            case NORTH -> 2;
            case SOUTH -> 3;
            case WEST -> 4;
            case EAST -> 5;
         };
      }

      return 0;
   }

}
