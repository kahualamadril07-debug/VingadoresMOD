package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemSuitFabricator (1.7.10): o fabricador de trajes
 * (NORMAL e COSMIC) como item, via renderer de tile com tile dummy.
 */
public enum RenderItemSuitFabricator {
   NORMAL(ModBlocks.suitFabricator),
   COSMIC(ModBlocks.cosmicFabricator);

   private final TileEntitySuitFabricator tile;

   RenderItemSuitFabricator(net.minecraft.world.level.block.Block block) {
      this.tile = new TileEntitySuitFabricator(BlockPos.ZERO, block.defaultBlockState());
   }

   public BuiltinItemRenderer renderer() {
      RenderItemSuitFabricator self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            pose.scale(0.65F, 0.65F, 0.65F);
            Ctx kind = kind(context);
            if (kind == Ctx.GUI) {
               guiSetup(pose);
               blockGuiHelper(pose);
               pose.translate(0.5F, 0.0F, 0.0F);
               rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
            } else if (kind == Ctx.ENTITY) {
               compensateHalf(pose);
               pose.translate(0.5F, 0.0F, 0.0F);
               rotateDeg(pose, -90.0F, 0.0F, 1.0F, 0.0F);
            } else {
               compensateHalf(pose);
               if (kind == Ctx.THIRD_PERSON) {
                  pose.translate(1.0F, 0.5F, 1.0F);
               } else {
                  pose.translate(0.5F, 1.0F, 1.0F);
               }
               rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
            }
            renderTileDummy(self.tile, pose, buffers, light, overlay, -0.5, -0.5, -0.5);
            pose.popPose();
         }
      };
   }
}
