package com.fiskmods.fisktag.client.render.block;

import com.fiskmods.fisktag.common.game.ObjectiveLocation;
import com.fiskmods.heroes.client.SHRenderHooks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockObjectiveMarker implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockObjectiveMarker() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      boolean flag = renderer.func_147784_q(block, x, y, z);
      int metadata = world.func_72805_g(x, y, z);
      float f = 0.0625F;
      renderer.func_147753_b(true);
      renderer.func_147770_b(f * 2.0F, f, f * 2.0F, 1.0F - f * 2.0F, 1.0F + f, 1.0F - f * 2.0F);
      renderer.func_147757_a(Blocks.field_150325_L.func_149691_a(1, ObjectiveLocation.ObjectiveType.fromOrdinal(metadata).metadata));
      flag |= renderer.func_147784_q(block, x, y, z);
      renderer.func_147771_a();
      renderer.func_147762_c();
      renderer.func_147753_b(false);
      return flag;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.field_78398_a;
      tessellator.func_78382_b();
      renderer.func_147753_b(true);
      SHRenderHooks.renderBlock(block, 0, renderer);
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
