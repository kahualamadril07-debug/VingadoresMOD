package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockRandomized implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockRandomized() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Random random = new Random(x * 267744905 + z * 37129384 + y * 107244378);
      renderer.uvRotateSouth = random.nextInt(4);
      renderer.uvRotateEast = random.nextInt(4);
      renderer.uvRotateWest = random.nextInt(4);
      renderer.uvRotateNorth = random.nextInt(4);
      renderer.uvRotateTop = random.nextInt(4);
      renderer.uvRotateBottom = random.nextInt(4);
      boolean flag = renderer.renderStandardBlock(block, x, y, z);
      renderer.uvRotateSouth = 0;
      renderer.uvRotateEast = 0;
      renderer.uvRotateWest = 0;
      renderer.uvRotateNorth = 0;
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      renderer.setRenderAllFaces(true);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.startDrawingQuads();
      SHRenderHooks.renderBlock(block, metadata, renderer);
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
