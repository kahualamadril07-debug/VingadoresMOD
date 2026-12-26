package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityTreadmill;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de RenderItemTreadmill (1.7.10): a esteira como item, via
 * renderer de tile com tile dummy; offsets por contexto do original.
 */
public enum RenderItemTreadmill {
   INSTANCE;

   private final TileEntityTreadmill tile = new TileEntityTreadmill(BlockPos.ZERO, ModBlocks.treadmill.defaultBlockState());

   public BuiltinItemRenderer renderer() {
      RenderItemTreadmill self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            pose.scale(0.6F, 0.6F, 0.6F);
            switch (kind(context)) {
               case GUI -> {
                  guiSetup(pose);
                  blockGuiHelper(pose);
                  rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
                  renderTileDummy(self.tile, pose, buffers, light, overlay, 0.0, -1.0, -0.5);
               }
               case ENTITY -> {
                  compensateHalf(pose);
                  renderTileDummy(self.tile, pose, buffers, light, overlay, -0.5, -0.5, -1.0);
               }
               case THIRD_PERSON -> {
                  compensateHalf(pose);
                  renderTileDummy(self.tile, pose, buffers, light, overlay, 0.5, 0.5, -0.5);
               }
               case FIRST_PERSON -> {
                  compensateHalf(pose);
                  renderTileDummy(self.tile, pose, buffers, light, overlay, 0.5, 0.75, 0.5);
               }
            }
            pose.popPose();
         }
      };
   }
}
