package com.fiskmods.fisktag.client.render.block;

import com.fiskmods.fisktag.common.block.BlockTeamSpawnMarker;
import com.fiskmods.fisktag.common.game.SpawnTeam;
import com.fiskmods.heroes.client.SHRenderHooks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public enum RenderBlockTeamSpawnMarker implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockTeamSpawnMarker() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      int metadata = world.func_72805_g(x, y, z);
      int dir = BlockDirectional.func_149895_l(metadata);
      float f = 0.0625F;
      if (dir == 0) {
         renderer.field_147867_u = 2;
         renderer.field_147865_v = 1;
         renderer.field_147869_t = 3;
      } else if (dir == 1) {
         renderer.field_147875_q = 3;
      } else if (dir == 2) {
         renderer.field_147867_u = 1;
         renderer.field_147865_v = 2;
         renderer.field_147871_s = 3;
      } else if (dir == 3) {
         renderer.field_147867_u = 3;
         renderer.field_147865_v = 3;
         renderer.field_147873_r = 3;
      }

      boolean flag = renderer.func_147784_q(block, x, y, z);
      renderer.field_147867_u = 0;
      renderer.field_147865_v = 0;
      renderer.field_147873_r = 0;
      renderer.field_147875_q = 0;
      renderer.field_147869_t = 0;
      renderer.field_147871_s = 0;
      SpawnTeam team = BlockTeamSpawnMarker.getTeam(metadata);
      int woolColor = team == SpawnTeam.RED ? 14 : (team == SpawnTeam.BLUE ? 11 : 0);
      renderer.func_147753_b(true);
      renderer.func_147770_b(f * 2.0F, f, f * 2.0F, 1.0F - f * 2.0F, 1.0F + f, 1.0F - f * 2.0F);
      renderer.func_147757_a(Blocks.field_150325_L.func_149691_a(1, woolColor));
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
      renderer.field_147867_u = 2;
      renderer.field_147865_v = 1;
      renderer.field_147869_t = 3;
      SHRenderHooks.renderBlock(block, 0, renderer);
      renderer.field_147867_u = 0;
      renderer.field_147865_v = 0;
      renderer.field_147873_r = 0;
      renderer.field_147875_q = 0;
      renderer.field_147869_t = 0;
      renderer.field_147871_s = 0;
      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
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
