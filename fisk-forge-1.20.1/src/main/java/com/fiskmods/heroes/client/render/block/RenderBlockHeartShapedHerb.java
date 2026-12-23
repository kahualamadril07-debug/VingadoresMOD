package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.common.block.BlockHeartShapedHerb;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.EntityRenderer;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;

public enum RenderBlockHeartShapedHerb implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockHeartShapedHerb() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int metadata = world.getBlockMetadata(x, y, z);
      float f = world.getBlockState(x, y - 1, z) == Blocks.farmland ? 0.0625F : 0.0F;
      long l = x * 3129871 ^ z * 116129781L ^ y;
      l = l * l * 42317861L + l * 11L;
      double x1 = x + ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.5;
      double z1 = z + ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.5;
      boolean wild = ModBlocks.heartShapedHerb.getStage(metadata) == 6;
      int i = 0;
      if (wild) {
         metadata = (int)Math.abs((l & 7L) % 5L);
         l = l * l * 42317861L + l * 11L;
         i = 1;
      }

      for (; i < 3; i++) {
         BlockHeartShapedHerb.renderPass = i;
         tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
         int color = block.colorMultiplier(world, x, y, z);
         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         if (EntityRenderer.anaglyphEnable) {
            r = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
            g = (r * 30.0F + g * 70.0F) / 100.0F;
            b = (r * 30.0F + b * 70.0F) / 100.0F;
         }

         tessellator.setColorOpaque_F(r, g, b);
         if (i < 2) {
            renderer.drawCrossedSquares(renderer.getBlockIconFromSideAndMetadata(block, 0, metadata), x1, y - f, z1, 1.0F);
         } else if (wild) {
            double x0 = x + ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.25 + 0.001;
            double y0 = y + ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.5 - 0.25;
            double z0 = z + ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.25 - 0.001;
            renderer.drawCrossedSquares(renderer.getBlockIconFromSideAndMetadata(Blocks.tallgrass, 0, 1), x0, y0 - f, z0, 1.0F);
         } else {
            renderer.renderBlockCropsImpl(block, metadata, x, y - f, z);
         }
      }

      return true;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return RENDER_ID;
   }
}
