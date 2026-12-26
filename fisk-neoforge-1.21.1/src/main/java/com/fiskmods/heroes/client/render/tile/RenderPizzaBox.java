package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelPizzaBox;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/** Port fiel de RenderPizzaBox (1.7.10): caixa de pizza com tampa articulada. */
public class RenderPizzaBox extends BlockEntityRenderer<TileEntityPizzaBox> {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/pizza_box.png");
   public static final ModelPizzaBox MODEL = new ModelPizzaBox(ModelPizzaBox.createBodyLayer().bakeRoot());

   public RenderPizzaBox(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityPizzaBox tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      float t = SHRenderHelper.interpolate(tile.lidOpenTimer, tile.prevLidOpenTimer);
      t = 1.0F - t;
      t = 1.0F - t * t;
      poseStack.pushPose();
      poseStack.translate(0.5F, 0.02F, 0.5F);
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(tile.rotation * 90)));
      if (metadata < 8) {
         MODEL_PIZZA_RENDER(poseStack, bufferSource, metadata & 7);
      }

      poseStack.scale(-1.0F, -1.0F, 1.0F);
      poseStack.translate(0.0F, 0.01F, 0.0F);
      MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, packedOverlay, -1, t);
      poseStack.popPose();
   }

   private static void MODEL_PIZZA_RENDER(PoseStack poseStack, MultiBufferSource bufferSource, int metadata) {
      RenderPizza.MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(RenderPizza.TEXTURE)), metadata);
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
