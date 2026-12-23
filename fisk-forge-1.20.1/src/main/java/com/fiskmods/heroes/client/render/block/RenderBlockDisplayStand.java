package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.client.compat.ISimpleBlockRenderingHandler;
import com.fiskmods.heroes.client.compat.RenderingRegistry;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;
import com.fiskmods.heroes.client.compat.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.BlockGetter;
import com.fiskmods.heroes.client.compat.GL11;

public enum RenderBlockDisplayStand implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockDisplayStand() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = false;
      boolean ao = renderer.enableAO;
      int metadata = world.getBlockMetadata(x, y, z);
      Map<List<AABB>, BlockStack> map = BlockDisplayStand.getExtraBounds(world, x, y, z);
      renderer.setRenderAllFaces(true);
      renderer.enableAO = false;

      for (Entry<List<AABB>, BlockStack> e : map.entrySet()) {
         BlockStack stack = e.getValue();
         if (stack != null && stack.block.defaultBlockState() != Material.air && stack.block.canRenderInPass(block.getRenderBlockPass())) {
            renderer.setOverrideBlockTexture(stack.block.getIcon(1, stack.metadata));
            BlockDisplayStand.renderingBlock = stack;

            for (AABB aabb : e.getKey()) {
               boolean flag1 = false;
               int renderY = y;
               if (metadata < 8) {
                  if (aabb.minY >= 1.0) {
                     renderY++;
                  }
               } else if (aabb.minY <= 1.0) {
                  renderY--;
               }

               if (aabb.minY - 1.0 >= 0.0) {
                  aabb.minY--;
                  aabb.maxY--;
                  Tessellator.instance.addTranslation(0.0F, 1.0F, 0.0F);
                  flag1 = true;
               }

               int translation = y - renderY;
               if (translation != 0) {
                  Tessellator.instance.addTranslation(0.0F, translation, 0.0F);
               }

               renderer.setRenderBounds(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
               flag |= renderer.renderStandardBlock(block, x, renderY, z);
               if (translation != 0) {
                  Tessellator.instance.addTranslation(0.0F, -translation, 0.0F);
               }

               if (flag1) {
                  Tessellator.instance.addTranslation(0.0F, -1.0F, 0.0F);
               }
            }
         }
      }

      BlockDisplayStand.renderingBlock = null;
      renderer.clearOverrideBlockTexture();
      renderer.setRenderAllFaces(false);
      renderer.enableAO = ao;
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      block.setBlockBoundsForItemRender();
      renderer.setRenderBoundsFromBlock(block);
      renderer.setOverrideBlockTexture(Blocks.stone_slab.getIcon(0, 0));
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
