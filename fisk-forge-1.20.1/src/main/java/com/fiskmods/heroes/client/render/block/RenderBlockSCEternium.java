package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockSCEternium implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockSCEternium() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean hasNoOverride = !renderer.hasOverrideBlockTexture();
      boolean flag = false;
      float f = 0.0625F;
      float f1 = f * 3.0F;
      renderer.setRenderAllFaces(true);
      if (hasNoOverride) {
         renderer.setOverrideBlockTexture(ModBlocks.eterniumBlock.getIcon(0, 0));
      }

      renderer.setRenderBounds(f1, f1, f1, 1.0F - f1, 1.0F - f1, 1.0F - f1);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      if (hasNoOverride) {
         renderer.setOverrideBlockTexture(Blocks.iron_bars.getIcon(0, 0));
      }

      renderer.setRenderBounds(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      if (hasNoOverride) {
         renderer.setOverrideBlockTexture(ModBlocks.nexusBricks.getIcon(0, 0));
      }

      float minY = 0.0F;
      float maxY = 1.0F;
      float w = f * 1.0F;
      float h = f * 2.0F;
      if (world.getBlockState(x, y - 1, z) != block) {
         minY = h;
         renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, minY, 1.0);
         flag |= renderer.renderStandardBlock(block, x, y, z);
      }

      if (world.getBlockState(x, y + 1, z) != block) {
         maxY = 1.0F - h;
         renderer.setRenderBounds(0.0, maxY, 0.0, 1.0, 1.0, 1.0);
         flag |= renderer.renderStandardBlock(block, x, y, z);
      }

      renderer.setRenderBounds(0.0, minY, 0.0, w, maxY, w);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      renderer.setRenderBounds(1.0F - w, minY, 1.0F - w, 1.0, maxY, 1.0);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      renderer.setRenderBounds(1.0F - w, minY, 0.0, 1.0, maxY, w);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      renderer.setRenderBounds(0.0, minY, 1.0F - w, w, maxY, 1.0);
      flag |= renderer.renderStandardBlock(block, x, y, z);
      if (hasNoOverride) {
         renderer.clearOverrideBlockTexture();
      }

      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      float f = 0.0625F;
      float f1 = f * 3.0F;
      float w = f * 1.0F;
      float h = f * 2.0F;
      tessellator.startDrawingQuads();
      renderer.setRenderAllFaces(true);
      renderer.setOverrideBlockTexture(ModBlocks.eterniumBlock.getIcon(0, 0));
      renderer.setRenderBounds(f1, f1, f1, 1.0F - f1, 1.0F - f1, 1.0F - f1);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setOverrideBlockTexture(Blocks.iron_bars.getIcon(0, 0));
      renderer.setRenderBounds(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setOverrideBlockTexture(ModBlocks.nexusBricks.getIcon(0, 0));
      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, h, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setRenderBounds(0.0, 1.0F - h, 0.0, 1.0, 1.0, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setRenderBounds(0.0, h, 0.0, w, 1.0F - h, w);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setRenderBounds(1.0F - w, h, 1.0F - w, 1.0, 1.0F - h, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setRenderBounds(1.0F - w, h, 0.0, 1.0, 1.0F - h, w);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.setRenderBounds(0.0, h, 1.0F - w, w, 1.0F - h, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.clearOverrideBlockTexture();
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.draw();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return RENDER_ID;
   }
}
