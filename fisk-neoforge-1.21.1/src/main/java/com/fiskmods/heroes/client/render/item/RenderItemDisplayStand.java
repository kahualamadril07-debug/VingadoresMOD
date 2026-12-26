package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Port fiel de RenderItemDisplayStand (1.7.10): os quatro suportes de
 * exposicao como item, via renderer de tile com tile dummy e a cor do
 * stack (damage = cor da la).
 *
 * <p>NOTA: a passada extra de bloco parcial via RenderBlocks do original
 * nao tem equivalente no 1.21.1 (o renderer de tile do port desenha o
 * suporte completo).</p>
 */
public enum RenderItemDisplayStand {
   INSTANCE;

   private final TileEntityDisplayStand woolTile = new TileEntityDisplayStand(BlockPos.ZERO, ModBlocks.displayStand.defaultBlockState());
   private final TileEntityDisplayStand glassTile = new TileEntityDisplayStand(BlockPos.ZERO, ModBlocks.glassDisplayStand.defaultBlockState());
   private final TileEntityDisplayStand clayTile = new TileEntityDisplayStand(BlockPos.ZERO, ModBlocks.clayDisplayStand.defaultBlockState());
   private final TileEntityDisplayStand woodTile = new TileEntityDisplayStand(BlockPos.ZERO, ModBlocks.woodDisplayStand.defaultBlockState());

   public BuiltinItemRenderer renderer() {
      RenderItemDisplayStand self = this;
      return new BuiltinItemRenderer() {
         @Override
         public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            pose.pushPose();
            pose.scale(0.6F, 0.6F, 0.6F);
            Ctx kind = kind(context);
            if (kind == Ctx.GUI) {
               guiSetup(pose);
               blockGuiHelper(pose);
               pose.translate(0.0F, -0.5F, 0.0F);
            } else if (kind == Ctx.ENTITY) {
               compensateHalf(pose);
               pose.translate(0.0F, -0.5F, 0.0F);
            } else {
               compensateHalf(pose);
               if (kind == Ctx.THIRD_PERSON) {
                  pose.translate(1.0F, 0.5F, 1.0F);
               } else {
                  pose.translate(0.5F, 0.5F, 0.5F);
               }
               rotateDeg(pose, 180.0F, 0.0F, 1.0F, 0.0F);
            }
            Block block = stack.getItem() instanceof BlockItem bi ? bi.getBlock() : ModBlocks.displayStand;
            TileEntityDisplayStand tile = self.woolTile;
            if (block == ModBlocks.glassDisplayStand) {
               tile = self.glassTile;
            } else if (block == ModBlocks.clayDisplayStand) {
               tile = self.clayTile;
            } else if (block == ModBlocks.woodDisplayStand) {
               tile = self.woodTile;
            }
            tile.setColor(stack.getDamageValue());
            renderTileDummy(tile, pose, buffers, light, overlay, -0.5, -0.5, -0.5);
            pose.popPose();
         }
      };
   }
}
