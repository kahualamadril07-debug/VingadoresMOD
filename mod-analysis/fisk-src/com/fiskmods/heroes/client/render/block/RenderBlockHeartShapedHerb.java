package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.common.block.BlockHeartShapedHerb;
import com.fiskmods.heroes.common.block.ModBlocks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;

public enum RenderBlockHeartShapedHerb implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockHeartShapedHerb() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      int metadata = world.func_72805_g(x, y, z);
      float f = world.func_147439_a(x, y - 1, z) == Blocks.field_150458_ak ? 0.0625F : 0.0F;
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
         tessellator.func_78380_c(block.func_149677_c(world, x, y, z));
         int color = block.func_149720_d(world, x, y, z);
         float r = (color >> 16 & 0xFF) / 255.0F;
         float g = (color >> 8 & 0xFF) / 255.0F;
         float b = (color & 0xFF) / 255.0F;
         if (EntityRenderer.field_78517_a) {
            r = (r * 30.0F + g * 59.0F + b * 11.0F) / 100.0F;
            g = (r * 30.0F + g * 70.0F) / 100.0F;
            b = (r * 30.0F + b * 70.0F) / 100.0F;
         }

         tessellator.func_78386_a(r, g, b);
         if (i < 2) {
            renderer.func_147765_a(renderer.func_147787_a(block, 0, metadata), x1, y - f, z1, 1.0F);
         } else if (wild) {
            double x0 = x + ((float)(l >> 16 & 15L) / 15.0F - 0.5) * 0.25 + 0.001;
            double y0 = y + ((float)(l >> 20 & 15L) / 15.0F - 1.0) * 0.5 - 0.25;
            double z0 = z + ((float)(l >> 24 & 15L) / 15.0F - 0.5) * 0.25 - 0.001;
            renderer.func_147765_a(renderer.func_147787_a(Blocks.field_150329_H, 0, 1), x0, y0 - f, z0, 1.0F);
         } else {
            renderer.func_147795_a(block, metadata, x, y - f, z);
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
