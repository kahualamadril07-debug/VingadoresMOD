package com.fiskmods.fisktag.client.render.block;

import com.fiskmods.fisktag.common.block.BlockTeamSpawnMarker;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockTeamSpawnMarker implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockTeamSpawnMarker() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      int metadata = world.getBlockMetadata(x, y, z);
      int dir = HorizontalDirectionalBlock.getDirection(metadata);
      float f = 0.0625F;
      if (dir == 0) {
         renderer.uvRotateTop = 2;
         renderer.uvRotateBottom = 1;
         renderer.uvRotateNorth = 3;
      } else if (dir == 1) {
         renderer.uvRotateEast = 3;
      } else if (dir == 2) {
         renderer.uvRotateTop = 1;
         renderer.uvRotateBottom = 2;
         renderer.uvRotateSouth = 3;
      } else if (dir == 3) {
         renderer.uvRotateTop = 3;
         renderer.uvRotateBottom = 3;
         renderer.uvRotateWest = 3;
      }

      boolean flag = renderer.renderStandardBlock(block, x, y, z);
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
      renderer.uvRotateWest = 0;
      renderer.uvRotateEast = 0;
      renderer.uvRotateNorth = 0;
      renderer.uvRotateSouth = 0;
      SpawnTeam team = BlockTeamSpawnMarker.getTeam(metadata);
      int woolColor = team == SpawnTeam.RED ? 14 : (team == SpawnTeam.BLUE ? 11 : 0);
      renderer.setRenderAllFaces(true);
      renderer.overrideBlockBounds(f * 2.0F, f, f * 2.0F, 1.0F - f * 2.0F, 1.0F + f, 1.0F - f * 2.0F);
      renderer.setOverrideBlockTexture(Blocks.wool.getIcon(1, woolColor));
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
      renderer.uvRotateTop = 2;
      renderer.uvRotateBottom = 1;
      renderer.uvRotateNorth = 3;
      SHRenderHooks.renderBlock(block, 0, renderer);
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
      renderer.uvRotateWest = 0;
      renderer.uvRotateEast = 0;
      renderer.uvRotateNorth = 0;
      renderer.uvRotateSouth = 0;
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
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
