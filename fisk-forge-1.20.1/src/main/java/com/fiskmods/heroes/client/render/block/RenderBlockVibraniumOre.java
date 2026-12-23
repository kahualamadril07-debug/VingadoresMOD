package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.BlockVibraniumOre;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockVibraniumOre implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockVibraniumOre() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = false;
      BlockVibraniumOre.renderPass = 1;
      flag |= renderer.renderStandardBlock(block, x, y, z);
      BlockVibraniumOre.renderPass = 0;
      return flag | renderer.renderStandardBlock(block, x, y, z);
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      renderer.setRenderAllFaces(true);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.startDrawingQuads();
      BlockVibraniumOre.renderPass = 1;
      SHRenderHooks.renderBlock(block, metadata, renderer);
      tessellator.draw();
      tessellator.startDrawingQuads();
      BlockVibraniumOre.renderPass = 0;
      SHRenderHooks.renderBlock(block, metadata, renderer);
      SHRenderHelper.setLighting(15728880);
      tessellator.draw();
      SHRenderHelper.resetLighting();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return RENDER_ID;
   }
}
