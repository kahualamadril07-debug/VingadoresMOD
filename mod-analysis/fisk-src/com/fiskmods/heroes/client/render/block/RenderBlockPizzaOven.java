package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.BlockPizzaOven;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockPizzaOven implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockPizzaOven() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      int metadata = world.func_72805_g(x, y, z);
      int rotation = metadata & 3;
      boolean flag = false;
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      BlockPizzaOven.renderingMetadata = metadata;
      BlockPizzaOven.renderingInside = false;
      BlockPizzaOven.renderingPart = -1;
      renderer.func_147782_a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
      flag = renderer.func_147784_q(block, x, y, z);
      BlockPizzaOven.renderingPart = 1;
      renderer.field_147867_u = new int[]{3, 2, 0, 1}[rotation];
      renderer.func_147782_a(0.0, 0.0, 0.0, 1.0, f0, 1.0);
      flag = renderer.func_147784_q(block, x, y, z);
      renderer.field_147867_u = 0;
      BlockPizzaOven.renderingPart = 0;
      renderer.field_147865_v = new int[]{2, 3, 1, 0}[rotation];
      renderer.func_147782_a(0.0, f1, 0.0, 1.0, 1.0, 1.0);
      flag = renderer.func_147784_q(block, x, y, z);
      renderer.field_147865_v = 0;
      if (rotation != 0 && rotation != 2) {
         BlockPizzaOven.renderingInside = true;
         BlockPizzaOven.renderingPart = 3;
         renderer.field_147842_e = rotation == 1;
         renderer.func_147782_a(0.0, f0, 0.0, 1.0, f1, f * 2.0F);
         flag = renderer.func_147784_q(block, x, y, z);
         BlockPizzaOven.renderingPart = 2;
         renderer.field_147842_e = rotation != 1;
         renderer.func_147782_a(0.0, f0, 1.0F - f * 2.0F, 1.0, f1, 1.0);
         flag = renderer.func_147784_q(block, x, y, z);
         renderer.field_147842_e = false;
         BlockPizzaOven.renderingInside = false;
         if (rotation == 3) {
            BlockPizzaOven.renderingPart = 4;
            renderer.func_147782_a(1.0F - f * 2.0F, f0, f * 2.0F, 1.0, f1, 1.0F - f * 2.0F);
            flag = renderer.func_147784_q(block, x, y, z);
         } else {
            BlockPizzaOven.renderingPart = 5;
            renderer.func_147782_a(0.0, f0, f * 2.0F, f * 2.0F, f1, 1.0F - f * 2.0F);
            flag = renderer.func_147784_q(block, x, y, z);
         }
      } else {
         BlockPizzaOven.renderingInside = true;
         renderer.field_147842_e = rotation == 0;
         BlockPizzaOven.renderingPart = 5;
         renderer.func_147782_a(0.0, f0, 0.0, f * 2.0F, f1, 1.0);
         flag = renderer.func_147784_q(block, x, y, z);
         renderer.field_147842_e = rotation != 0;
         BlockPizzaOven.renderingPart = 4;
         renderer.func_147782_a(1.0F - f * 2.0F, f0, 0.0, 1.0, f1, 1.0);
         flag = renderer.func_147784_q(block, x, y, z);
         renderer.field_147842_e = false;
         BlockPizzaOven.renderingInside = false;
         if (rotation == 0) {
            BlockPizzaOven.renderingPart = 2;
            renderer.func_147782_a(f * 2.0F, f0, 1.0F - f * 2.0F, 1.0F - f * 2.0F, f1, 1.0);
            flag = renderer.func_147784_q(block, x, y, z);
         } else {
            BlockPizzaOven.renderingPart = 3;
            renderer.func_147782_a(f * 2.0F, f0, 0.0, 1.0F - f * 2.0F, f1, f * 2.0F);
            flag = renderer.func_147784_q(block, x, y, z);
         }
      }

      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      renderer.func_147753_b(true);
      int var9 = 2;
      float f = 0.0625F;
      float f0 = f * 5.0F;
      float f1 = f * 10.0F;
      BlockPizzaOven.renderingPart = 1;
      renderer.field_147867_u = 0;
      renderer.func_147782_a(0.0, 0.0, 0.0, 1.0, f0, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.field_147867_u = 0;
      BlockPizzaOven.renderingPart = 0;
      renderer.field_147865_v = 1;
      renderer.func_147782_a(0.0, f1, 0.0, 1.0, 1.0, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.field_147865_v = 0;
      BlockPizzaOven.renderingPart = 5;
      renderer.func_147782_a(0.0, f0, 0.0, f * 2.0F, f1, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      BlockPizzaOven.renderingPart = 4;
      renderer.field_147842_e = true;
      renderer.func_147782_a(1.0F - f * 2.0F, f0, 0.0, 1.0, f1, 1.0);
      SHRenderHooks.renderBlock(block, var9, renderer);
      renderer.field_147842_e = false;
      BlockPizzaOven.renderingPart = 3;
      renderer.func_147782_a(f * 2.0F, f0, 0.0, 1.0F - f * 2.0F, f1, f * 2.0F);
      SHRenderHooks.renderBlock(block, var9, renderer);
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
