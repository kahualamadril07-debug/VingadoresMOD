package com.fiskmods.fisktag.client.render.block;

import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockObjectiveMarker implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockObjectiveMarker() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = renderer.renderStandardBlock(block, x, y, z);
      int metadata = world.getBlockMetadata(x, y, z);
      float f = 0.0625F;
      renderer.setRenderAllFaces(true);
      renderer.overrideBlockBounds(f * 2.0F, f, f * 2.0F, 1.0F - f * 2.0F, 1.0F + f, 1.0F - f * 2.0F);
      renderer.setOverrideBlockTexture(Blocks.wool.getIcon(1, ObjectiveLocation.ObjectiveType.fromOrdinal(metadata).metadata));
      flag |= renderer.renderStandardBlock(block, x, y, z);
      renderer.clearOverrideBlockTexture();
      renderer.unlockBlockBounds();
      renderer.setRenderAllFaces(false);
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      renderer.setRenderAllFaces(true);
      SHRenderHooks.renderBlock(block, 0, renderer);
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
