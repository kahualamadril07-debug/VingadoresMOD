package com.fiskmods.heroes.client.render.block;

import com.fiskmods.heroes.common.block.ModBlocks;
import net.minecraftforge.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.common.compat.IIcon;
import net.minecraft.world.level.IBlockAccess;

public enum RenderBlockRadiantOlivineSmear implements ISimpleBlockRenderingHandler {
   INSTANCE;

   public static final int RENDER_ID = RenderingRegistry.getNextAvailableRenderId();

   RenderBlockRadiantOlivineSmear() {
   }

   public boolean renderWorldBlock(BlockGetter world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Random rand = new Random(x * 267744905 + z * 37129384 + y * 107244378);
      Tessellator tessellator = Tessellator.instance;
      int metadata = world.getBlockMetadata(x, y, z);
      int rot = rand.nextInt(4);
      double d = 0.015625;
      IIcon icon = block.getIcon(0, metadata);
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_I(-1);
      float minU;
      float minV;
      float maxU;
      float maxV;
      if (rot == 1) {
         minU = icon.getMaxU();
         minV = icon.getMinV();
         maxU = icon.getMinU();
         maxV = icon.getMaxV();
      } else if (rot == 2) {
         minU = icon.getMinU();
         minV = icon.getMaxV();
         maxU = icon.getMaxU();
         maxV = icon.getMinV();
      } else if (rot == 3) {
         minU = icon.getMaxU();
         minV = icon.getMaxV();
         maxU = icon.getMinU();
         maxV = icon.getMinV();
      } else {
         minU = icon.getMinU();
         minV = icon.getMinV();
         maxU = icon.getMaxU();
         maxV = icon.getMaxV();
      }

      if (block == ModBlocks.radiantOlivineDust2) {
         tessellator.addVertexWithUV(x + 1, y + d, z + 1, maxU, maxV);
         tessellator.addVertexWithUV(x + 1, y + d, z + 0, maxU, minV);
         tessellator.addVertexWithUV(x + 0, y + d, z + 0, minU, minV);
         tessellator.addVertexWithUV(x + 0, y + d, z + 1, minU, maxV);
      }

      if ((metadata & 1) != 0) {
         tessellator.addVertexWithUV(x + 1, y + 1, z + 1 - d, maxU, maxV);
         tessellator.addVertexWithUV(x + 1, y + 0, z + 1 - d, maxU, minV);
         tessellator.addVertexWithUV(x + 0, y + 0, z + 1 - d, minU, minV);
         tessellator.addVertexWithUV(x + 0, y + 1, z + 1 - d, minU, maxV);
      }

      if ((metadata & 2) != 0) {
         tessellator.addVertexWithUV(x + 0, y + 0, z + d, minU, minV);
         tessellator.addVertexWithUV(x + 1, y + 0, z + d, maxU, minV);
         tessellator.addVertexWithUV(x + 1, y + 1, z + d, maxU, maxV);
         tessellator.addVertexWithUV(x + 0, y + 1, z + d, minU, maxV);
      }

      if ((metadata & 4) != 0) {
         tessellator.addVertexWithUV(x + 1 - d, y + 0, z + 0, minU, minV);
         tessellator.addVertexWithUV(x + 1 - d, y + 0, z + 1, maxU, minV);
         tessellator.addVertexWithUV(x + 1 - d, y + 1, z + 1, maxU, maxV);
         tessellator.addVertexWithUV(x + 1 - d, y + 1, z + 0, minU, maxV);
      }

      if ((metadata & 8) != 0) {
         tessellator.addVertexWithUV(x + d, y + 1, z + 1, maxU, maxV);
         tessellator.addVertexWithUV(x + d, y + 0, z + 1, maxU, minV);
         tessellator.addVertexWithUV(x + d, y + 0, z + 0, minU, minV);
         tessellator.addVertexWithUV(x + d, y + 1, z + 0, minU, maxV);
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
