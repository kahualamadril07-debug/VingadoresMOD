package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelTreadmill;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/** Port fiel de RenderTreadmill (1.7.10): esteira animada pela velocidade do jogador. */
public class RenderTreadmill extends BlockEntityRenderer<TileEntityTreadmill> {
   private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/treadmill.png");
   private final ModelTreadmill model = new ModelTreadmill(ModelTreadmill.createBodyLayer().bakeRoot());

   public RenderTreadmill(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityTreadmill tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      poseStack.pushPose();
      poseStack.translate(0.5F, 1.5F, 0.5F);
      poseStack.scale(1.0F, -1.0F, -1.0F);
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(metadata * 90 + 180)));
      if (metadata < 8) {
         float scale = 1.225F;
         poseStack.scale(scale, scale, scale);
         poseStack.translate(0.0F, -0.275F, 0.1F);
         this.model.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture)), packedLight, packedOverlay, -1, tile);
      }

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
