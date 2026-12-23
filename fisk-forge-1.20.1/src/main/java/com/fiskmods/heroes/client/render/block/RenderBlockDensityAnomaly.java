package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockDensityAnomaly implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockDensityAnomaly() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      return false;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      renderer.setRenderAllFaces(true);
      if (metadata == BlockDensityAnomaly.CoreType.BLACK.ordinal()) {
         GL11.glColor4f(0.0F, 0.0F, 0.0F, 1.0F);
      }

      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.startDrawingQuads();
      BlockDensityAnomaly.renderPass = 1;
      SHRenderHooks.renderBlock(block, metadata, renderer);
      tessellator.draw();
      tessellator.startDrawingQuads();
      BlockDensityAnomaly.renderPass = 0;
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
