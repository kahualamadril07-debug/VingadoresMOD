package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.BlockPizzaOven;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockPizzaOven implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockPizzaOven() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      int metadata = world.getBlockMetadata(x, y, z);
      int rotation = metadata & 3;
      boolean flag = false;
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      BlockPizzaOven.renderingMetadata = metadata;
      BlockPizzaOven.renderingInside = false;
      BlockPizzaOven.renderingPart = -1;
      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      flag = renderer.renderStandardBlock(block, x, y, z);
      BlockPizzaOven.renderingPart = 1;
      renderer.uvRotateTop = new int[]{3, 2, 0, 1}[rotation];
      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, f0, 1.0);
      flag = renderer.renderStandardBlock(block, x, y, z);
      renderer.uvRotateTop = 0;
      BlockPizzaOven.renderingPart = 0;
      renderer.uvRotateBottom = new int[]{2, 3, 1, 0}[rotation];
      renderer.setRenderBounds(0.0, f1, 0.0, 1.0, 1.0, 1.0);
      flag = renderer.renderStandardBlock(block, x, y, z);
      renderer.uvRotateBottom = 0;
      if (rotation != 0 && rotation != 2) {
         BlockPizzaOven.renderingInside = true;
         BlockPizzaOven.renderingPart = 3;
         renderer.flipTexture = rotation == 1;
         renderer.setRenderBounds(0.0, f0, 0.0, 1.0, f1, f * 2.0F);
         flag = renderer.renderStandardBlock(block, x, y, z);
         BlockPizzaOven.renderingPart = 2;
         renderer.flipTexture = rotation != 1;
         renderer.setRenderBounds(0.0, f0, 1.0F - f * 2.0F, 1.0, f1, 1.0);
         flag = renderer.renderStandardBlock(block, x, y, z);
         renderer.flipTexture = false;
         BlockPizzaOven.renderingInside = false;
         if (rotation == 3) {
            BlockPizzaOven.renderingPart = 4;
            renderer.setRenderBounds(1.0F - f * 2.0F, f0, f * 2.0F, 1.0, f1, 1.0F - f * 2.0F);
            flag = renderer.renderStandardBlock(block, x, y, z);
         } else {
            BlockPizzaOven.renderingPart = 5;
            renderer.setRenderBounds(0.0, f0, f * 2.0F, f * 2.0F, f1, 1.0F - f * 2.0F);
            flag = renderer.renderStandardBlock(block, x, y, z);
         }
      } else {
         BlockPizzaOven.renderingInside = true;
         renderer.flipTexture = rotation == 0;
         BlockPizzaOven.renderingPart = 5;
         renderer.setRenderBounds(0.0, f0, 0.0, f * 2.0F, f1, 1.0);
         flag = renderer.renderStandardBlock(block, x, y, z);
         renderer.flipTexture = rotation != 0;
         BlockPizzaOven.renderingPart = 4;
         renderer.setRenderBounds(1.0F - f * 2.0F, f0, 0.0, 1.0, f1, 1.0);
         flag = renderer.renderStandardBlock(block, x, y, z);
         renderer.flipTexture = false;
         BlockPizzaOven.renderingInside = false;
         if (rotation == 0) {
            BlockPizzaOven.renderingPart = 2;
            renderer.setRenderBounds(f * 2.0F, f0, 1.0F - f * 2.0F, 1.0F - f * 2.0F, f1, 1.0);
            flag = renderer.renderStandardBlock(block, x, y, z);
         } else {
            BlockPizzaOven.renderingPart = 3;
            renderer.setRenderBounds(f * 2.0F, f0, 0.0, 1.0F - f * 2.0F, f1, f * 2.0F);
            flag = renderer.renderStandardBlock(block, x, y, z);
         }
      }

      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      renderer.setRenderAllFaces(true);
      int var9 = 2;
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      BlockPizzaOven.renderingPart = 1;
      renderer.uvRotateTop = 0;
      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, f0, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.uvRotateTop = 0;
      BlockPizzaOven.renderingPart = 0;
      renderer.uvRotateBottom = 1;
      renderer.setRenderBounds(0.0, f1, 0.0, 1.0, 1.0, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.uvRotateBottom = 0;
      BlockPizzaOven.renderingPart = 5;
      renderer.setRenderBounds(0.0, f0, 0.0, f * 2.0F, f1, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      BlockPizzaOven.renderingPart = 4;
      renderer.flipTexture = true;
      renderer.setRenderBounds(1.0F - f * 2.0F, f0, 0.0, 1.0, f1, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.flipTexture = false;
      BlockPizzaOven.renderingPart = 3;
      renderer.setRenderBounds(f * 2.0F, f0, 0.0, 1.0F - f * 2.0F, f1, f * 2.0F);
      SHRenderHooks.renderBlock(block, var9, renderer);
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
