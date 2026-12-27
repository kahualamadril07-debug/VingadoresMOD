package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelSuitFabricator;
import com.fiskmods.heroes.common.block.BlockSuitFabricator;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.fiskmods.heroes.client.model.tile.ModelSuitFabricator;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderSuitFabricator (1.7.10): gabinete do fabricante de trajes.
 * NOTA (1.21.1): a secao do jogador fantasma (ClientRenderHandler.fakePlayer,
 * planos de corte GL e feixe de impressao) fica adiada para o lote entity —
 * clip planes nao tem equivalente no BlockEntityRenderer do 1.21.1.
 */
public class RenderSuitFabricator implements BlockEntityRenderer<TileEntitySuitFabricator> {
   private static final ResourceLocation[] TEXTURE = new ResourceLocation[2];
   private static final ResourceLocation[] TEXTURE_LIGHTS = new ResourceLocation[2];
   private static final ModelSuitFabricator MODEL = new ModelSuitFabricator(ModelSuitFabricator.createBodyLayer().bakeRoot());

   public RenderSuitFabricator(BlockEntityRendererProvider.Context context) {
   }

   static {
      for (int i = 0; i < 2; i++) {
         String s = i == 0 ? "" : "cosmic_";
         TEXTURE[i] = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator.png");
         TEXTURE_LIGHTS[i] = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/" + s + "suit_fabricator_lights.png");
      }
   }

   @Override
   public void render(TileEntitySuitFabricator tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      if (!BlockSuitFabricator.isFront(metadata)) {
         poseStack.pushPose();
         poseStack.translate(0.5F, 0.5F, 0.5F);
         poseStack.scale(1.0F, -1.0F, -1.0F);
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians((metadata & 3) * 90 + 180)));
         if (BlockSuitFabricator.isVertical(metadata)) {
            poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90.0F)));
         }

         poseStack.pushPose();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.disableCull();
         poseStack.translate(0.0F, -1.0F, 0.0F);
         MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE[tile.isCosmic() ? 1 : 0])), packedLight, packedOverlay, -1);
         // fiel: setLighting(15728880) na camada de luzes
         MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE_LIGHTS[tile.isCosmic() ? 1 : 0])), 15728880, packedOverlay, -1);
         RenderSystem.enableCull();
         poseStack.popPose();
         poseStack.popPose();
      }
   }

   // fiel: metadata 1.7 reconstruída das properties (índice do fabricator | vertical 4 | front 8)
   private static int metadata(BlockEntity tile) {
      net.minecraft.world.level.block.state.BlockState state = tile.getBlockState();
      if (state.hasProperty(BlockSuitFabricator.FRONT)
         && state.hasProperty(BlockSuitFabricator.VERTICAL)
         && state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
         int metadata = BlockSuitFabricator.indexOf(state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING));
         if (state.getValue(BlockSuitFabricator.VERTICAL)) {
            metadata |= 4;
         }

         if (state.getValue(BlockSuitFabricator.FRONT)) {
            metadata |= 8;
         }

         return metadata;
      }

      return 0;
   }

}
