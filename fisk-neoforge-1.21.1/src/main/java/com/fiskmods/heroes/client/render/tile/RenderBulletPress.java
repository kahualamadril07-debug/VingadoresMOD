package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelBulletPress;
import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderBulletPress (1.7.10): prensa de balas animada.
 * NOTA (1.21.1): o overlay de rachadura (getBlockDestroyProgress + texture
 * matrix GL) fica adiado — o helper nao foi portado (lote util/entity).
 */
public class RenderBulletPress extends BlockEntityRenderer<TileEntityBulletPress> {
   public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/bullet_press.png");
   public static final ModelBulletPress MODEL = new ModelBulletPress(ModelBulletPress.createBodyLayer().bakeRoot());

   public RenderBulletPress(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityBulletPress tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      int metadata = metadata(tile);
      float f = SHRenderHelper.interpolate(tile.pressAmount, tile.prevPressAmount);
      poseStack.pushPose();
      poseStack.translate(0.5F, 1.5F, 0.5F);
      poseStack.scale(-1.0F, -1.0F, 1.0F);
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(metadata * 90)));
      MODEL.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), packedLight, packedOverlay, -1, f);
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
