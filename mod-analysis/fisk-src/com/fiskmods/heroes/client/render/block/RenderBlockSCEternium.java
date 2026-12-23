package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.ModBlocks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockSCEternium implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockSCEternium() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean hasNoOverride = !renderer.func_147744_b();
      boolean flag = false;
      float f = 0.0625F;
      float f1 = f * 3.0F;
      renderer.func_147753_b(true);
      if (hasNoOverride) {
         renderer.func_147757_a(ModBlocks.eterniumBlock.func_149691_a(0, 0));
      }

      renderer.func_147782_a(f1, f1, f1, 1.0F - f1, 1.0F - f1, 1.0F - f1);
      flag |= renderer.func_147784_q(block, x, y, z);
      if (hasNoOverride) {
         renderer.func_147757_a(Blocks.field_150411_aY.func_149691_a(0, 0));
      }

      renderer.func_147782_a(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      flag |= renderer.func_147784_q(block, x, y, z);
      if (hasNoOverride) {
         renderer.func_147757_a(ModBlocks.nexusBricks.func_149691_a(0, 0));
      }

      float minY = 0.0F;
      float maxY = 1.0F;
      float w = f * 1.0F;
      float h = f * 2.0F;
      if (world.func_147439_a(x, y - 1, z) != block) {
         minY = h;
         renderer.func_147782_a(0.0, 0.0, 0.0, 1.0, minY, 1.0);
         flag |= renderer.func_147784_q(block, x, y, z);
      }

      if (world.func_147439_a(x, y + 1, z) != block) {
         maxY = 1.0F - h;
         renderer.func_147782_a(0.0, maxY, 0.0, 1.0, 1.0, 1.0);
         flag |= renderer.func_147784_q(block, x, y, z);
      }

      renderer.func_147782_a(0.0, minY, 0.0, w, maxY, w);
      flag |= renderer.func_147784_q(block, x, y, z);
      renderer.func_147782_a(1.0F - w, minY, 1.0F - w, 1.0, maxY, 1.0);
      flag |= renderer.func_147784_q(block, x, y, z);
      renderer.func_147782_a(1.0F - w, minY, 0.0, 1.0, maxY, w);
      flag |= renderer.func_147784_q(block, x, y, z);
      renderer.func_147782_a(0.0, minY, 1.0F - w, w, maxY, 1.0);
      flag |= renderer.func_147784_q(block, x, y, z);
      if (hasNoOverride) {
         renderer.func_147771_a();
      }

      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float f = 0.0625F;
      float f1 = f * 3.0F;
      float w = f * 1.0F;
      float h = f * 2.0F;
      tessellator.func_78382_b();
      renderer.func_147753_b(true);
      renderer.func_147757_a(ModBlocks.eterniumBlock.func_149691_a(0, 0));
      renderer.func_147782_a(f1, f1, f1, 1.0F - f1, 1.0F - f1, 1.0F - f1);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147757_a(Blocks.field_150411_aY.func_149691_a(0, 0));
      renderer.func_147782_a(f, f, f, 1.0F - f, 1.0F - f, 1.0F - f);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147757_a(ModBlocks.nexusBricks.func_149691_a(0, 0));
      renderer.func_147782_a(0.0, 0.0, 0.0, 1.0, h, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147782_a(0.0, 1.0F - h, 0.0, 1.0, 1.0, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147782_a(0.0, h, 0.0, w, 1.0F - h, w);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147782_a(1.0F - w, h, 1.0F - w, 1.0, 1.0F - h, 1.0);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147782_a(1.0F - w, h, 0.0, 1.0, 1.0F - h, w);
      SHRenderHooks.renderBlock(block, metadata, renderer);
      renderer.func_147782_a(0.0, h, 1.0F - w, w, 1.0F - h, 1.0);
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
