package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockRandomized implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockRandomized() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Random rand = new Random(x * 267744905 + z * 37129384 + y * 107244378);
      renderer.field_147871_s = rand.nextInt(4);
      renderer.field_147875_q = rand.nextInt(4);
      renderer.field_147873_r = rand.nextInt(4);
      renderer.field_147869_t = rand.nextInt(4);
      renderer.field_147867_u = rand.nextInt(4);
      renderer.field_147865_v = rand.nextInt(4);
      boolean flag = renderer.func_147784_q(block, x, y, z);
      renderer.field_147871_s = 0;
      renderer.field_147875_q = 0;
      renderer.field_147873_r = 0;
      renderer.field_147869_t = 0;
      renderer.field_147867_u = 0;
      renderer.field_147865_v = 0;
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      renderer.func_147753_b(true);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.func_78382_b();
      SHRenderHooks.renderBlock(block, metadata, renderer);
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
