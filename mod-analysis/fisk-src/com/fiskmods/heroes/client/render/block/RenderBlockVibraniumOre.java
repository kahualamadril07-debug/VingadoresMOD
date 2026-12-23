package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.common.block.BlockVibraniumOre;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockVibraniumOre implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockVibraniumOre() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = false;
      BlockVibraniumOre.renderPass = 1;
      flag |= renderer.func_147784_q(block, x, y, z);
      BlockVibraniumOre.renderPass = 0;
      return flag | renderer.func_147784_q(block, x, y, z);
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      renderer.func_147753_b(true);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.func_78382_b();
      BlockVibraniumOre.renderPass = 1;
      SHRenderHooks.renderBlock(block, metadata, renderer);
      tessellator.func_78381_a();
      tessellator.func_78382_b();
      BlockVibraniumOre.renderPass = 0;
      SHRenderHooks.renderBlock(block, metadata, renderer);
      SHRenderHelper.setLighting(15728880);
      tessellator.func_78381_a();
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
