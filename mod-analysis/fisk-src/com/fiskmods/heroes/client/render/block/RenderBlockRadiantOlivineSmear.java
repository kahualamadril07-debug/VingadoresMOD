package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.common.block.ModBlocks;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import cpw.mods.fml.client.registry.RenderingRegistry;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public enum RenderBlockRadiantOlivineSmear implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockRadiantOlivineSmear() {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Random rand = new Random(x * 267744905 + z * 37129384 + y * 107244378);
      Tessellator tessellator = Tessellator.field_78398_a;
      int metadata = world.func_72805_g(x, y, z);
      int rot = rand.nextInt(4);
      double d = 0.015625;
      IIcon icon = block.func_149691_a(0, metadata);
      tessellator.func_78380_c(block.func_149677_c(world, x, y, z));
      tessellator.func_78378_d(-1);
      float minU;
      float minV;
      float maxU;
      float maxV;
      if (rot == 1) {
         minU = icon.func_94212_f();
         minV = icon.func_94206_g();
         maxU = icon.func_94209_e();
         maxV = icon.func_94210_h();
      } else if (rot == 2) {
         minU = icon.func_94209_e();
         minV = icon.func_94210_h();
         maxU = icon.func_94212_f();
         maxV = icon.func_94206_g();
      } else if (rot == 3) {
         minU = icon.func_94212_f();
         minV = icon.func_94210_h();
         maxU = icon.func_94209_e();
         maxV = icon.func_94206_g();
      } else {
         minU = icon.func_94209_e();
         minV = icon.func_94206_g();
         maxU = icon.func_94212_f();
         maxV = icon.func_94210_h();
      }

      if (block == ModBlocks.radiantOlivineDust2) {
         tessellator.func_78374_a(x + 1, y + d, z + 1, maxU, maxV);
         tessellator.func_78374_a(x + 1, y + d, z + 0, maxU, minV);
         tessellator.func_78374_a(x + 0, y + d, z + 0, minU, minV);
         tessellator.func_78374_a(x + 0, y + d, z + 1, minU, maxV);
      }

      if ((metadata & 1) != 0) {
         tessellator.func_78374_a(x + 1, y + 1, z + 1 - d, maxU, maxV);
         tessellator.func_78374_a(x + 1, y + 0, z + 1 - d, maxU, minV);
         tessellator.func_78374_a(x + 0, y + 0, z + 1 - d, minU, minV);
         tessellator.func_78374_a(x + 0, y + 1, z + 1 - d, minU, maxV);
      }

      if ((metadata & 2) != 0) {
         tessellator.func_78374_a(x + 0, y + 0, z + d, minU, minV);
         tessellator.func_78374_a(x + 1, y + 0, z + d, maxU, minV);
         tessellator.func_78374_a(x + 1, y + 1, z + d, maxU, maxV);
         tessellator.func_78374_a(x + 0, y + 1, z + d, minU, maxV);
      }

      if ((metadata & 4) != 0) {
         tessellator.func_78374_a(x + 1 - d, y + 0, z + 0, minU, minV);
         tessellator.func_78374_a(x + 1 - d, y + 0, z + 1, maxU, minV);
         tessellator.func_78374_a(x + 1 - d, y + 1, z + 1, maxU, maxV);
         tessellator.func_78374_a(x + 1 - d, y + 1, z + 0, minU, maxV);
      }

      if ((metadata & 8) != 0) {
         tessellator.func_78374_a(x + d, y + 1, z + 1, maxU, maxV);
         tessellator.func_78374_a(x + d, y + 0, z + 1, maxU, minV);
         tessellator.func_78374_a(x + d, y + 0, z + 0, minU, minV);
         tessellator.func_78374_a(x + d, y + 1, z + 0, minU, maxV);
      }

      return true;
   }

   public void renderInventoryBlock(Block block, int metadata, int modelID, RenderBlocks renderer) {
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return RENDER_ID;
   }
}
