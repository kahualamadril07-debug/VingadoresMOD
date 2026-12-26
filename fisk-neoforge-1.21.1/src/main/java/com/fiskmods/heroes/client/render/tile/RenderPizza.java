package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelPizza;
import com.fiskmods.heroes.common.tileentity.TileEntityPizza;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de RenderPizza (1.7.10): fatias da pizza por metadata. */
public class RenderPizza extends BlockEntityRenderer<TileEntityPizza> {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/pizza.png");
   public static final ModelPizza MODEL = new ModelPizza();

   public RenderPizza(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityPizza tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      poseStack.pushPose();
      poseStack.translate(0.5F, 0.0F, 0.5F);
      MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), metadata & 7);
      poseStack.popPose();
   }

   // NOTA (1.21.1): metadata 1.7 vira a propriedade FACING do bloco quando
   // existe (0=down,1=up,2=north,3=south,4=west,5=east); blocos sem FACING
   // no port ficam com metadata 0 (lote block completa as propriedades)
   private static int metadata(BlockEntity tile) {
      net.minecraft.world.level.block.state.BlockState state = tile.getBlockState();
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
