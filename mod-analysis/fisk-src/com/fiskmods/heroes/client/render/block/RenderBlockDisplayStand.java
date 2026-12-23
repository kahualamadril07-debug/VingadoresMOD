package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockDisplayStand implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockDisplayStand() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = false;
      boolean ao = renderer.field_147863_w;
      int metadata = world.func_72805_g(x, y, z);
      Map<List<AxisAlignedBB>, BlockStack> map = BlockDisplayStand.getExtraBounds(world, x, y, z);
      renderer.func_147753_b(true);
      renderer.field_147863_w = false;

      for (Entry<List<AxisAlignedBB>, BlockStack> e : map.entrySet()) {
         BlockStack stack = e.getValue();
         if (stack != null && stack.block.func_149688_o() != Material.field_151579_a && stack.block.canRenderInPass(block.func_149701_w())) {
            renderer.func_147757_a(stack.block.func_149691_a(1, stack.metadata));
            BlockDisplayStand.renderingBlock = stack;

            for (AxisAlignedBB aabb : e.getKey()) {
               boolean flag1 = false;
               int renderY = y;
               if (metadata < 8) {
                  if (aabb.field_72338_b >= 1.0) {
                     renderY++;
                  }
               } else if (aabb.field_72338_b <= 1.0) {
                  renderY--;
               }

               if (aabb.field_72338_b - 1.0 >= 0.0) {
                  aabb.field_72338_b--;
                  aabb.field_72337_e--;
                  Tessellator.field_78398_a.func_78372_c(0.0F, 1.0F, 0.0F);
                  flag1 = true;
               }

               int translation = y - renderY;
               if (translation != 0) {
                  Tessellator.field_78398_a.func_78372_c(0.0F, translation, 0.0F);
               }

               renderer.func_147782_a(aabb.field_72340_a, aabb.field_72338_b, aabb.field_72339_c, aabb.field_72336_d, aabb.field_72337_e, aabb.field_72334_f);
               flag |= renderer.func_147784_q(block, x, renderY, z);
               if (translation != 0) {
                  Tessellator.field_78398_a.func_78372_c(0.0F, -translation, 0.0F);
               }

               if (flag1) {
                  Tessellator.field_78398_a.func_78372_c(0.0F, -1.0F, 0.0F);
               }
            }
         }
      }

      BlockDisplayStand.renderingBlock = null;
      renderer.func_147771_a();
      renderer.func_147753_b(false);
      renderer.field_147863_w = ao;
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      block.func_149683_g();
      renderer.func_147775_a(block);
      renderer.func_147757_a(Blocks.field_150333_U.func_149691_a(0, 0));
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147771_a();
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.func_78381_a();
      GL11.glTranslatef(0.5F, 0.5F, 0.5F);
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return RENDER_ID;
   }
}
