package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenOlivine extends WorldGenerator {
   private Block terrainBlock;
   private Block genBlock;
   private int genMeta;
   private int veinSize;

   public WorldGenOlivine(Block block, int size) {
      this(block, size, Blocks.field_150348_b);
   }

   public WorldGenOlivine(Block block, int size, Block terrain) {
      this.genBlock = block;
      this.veinSize = size;
      this.terrainBlock = terrain;
   }

   public WorldGenOlivine(Block block, int meta, int size, Block terrain) {
      this(block, size, terrain);
      this.genMeta = meta;
   }

   public boolean func_76484_a(World world, Random rand, int x, int y, int z) {
      float f = rand.nextFloat() * (float) Math.PI;
      double d0 = x + 8 + MathHelper.func_76126_a(f) * this.veinSize / 8.0F;
      double d1 = x + 8 - MathHelper.func_76126_a(f) * this.veinSize / 8.0F;
      double d2 = z + 8 + MathHelper.func_76134_b(f) * this.veinSize / 8.0F;
      double d3 = z + 8 - MathHelper.func_76134_b(f) * this.veinSize / 8.0F;
      double d4 = y + rand.nextInt(3) - 2;
      double d5 = y + rand.nextInt(3) - 2;

      for (int l = 0; l <= this.veinSize; l++) {
         double d6 = d0 + (d1 - d0) * l / this.veinSize;
         double d7 = d4 + (d5 - d4) * l / this.veinSize;
         double d8 = d2 + (d3 - d2) * l / this.veinSize;
         double d9 = rand.nextDouble() * this.veinSize / 16.0;
         double d10 = (MathHelper.func_76126_a(l * (float) Math.PI / this.veinSize) + 1.0F) * d9 + 1.0;
         double d11 = (MathHelper.func_76126_a(l * (float) Math.PI / this.veinSize) + 1.0F) * d9 + 1.0;
         int minX = MathHelper.func_76128_c(d6 - d10 / 2.0);
         int minY = MathHelper.func_76128_c(d7 - d11 / 2.0);
         int minZ = MathHelper.func_76128_c(d8 - d10 / 2.0);
         int maxX = MathHelper.func_76128_c(d6 + d10 / 2.0);
         int maxY = MathHelper.func_76128_c(d7 + d11 / 2.0);
         int maxZ = MathHelper.func_76128_c(d8 + d10 / 2.0);

         for (int x1 = minX; x1 <= maxX; x1++) {
            double dx = (x1 + 0.5 - d6) / (d10 / 2.0);
            if (dx * dx < 1.0) {
               for (int y1 = minY; y1 <= maxY; y1++) {
                  double dy = (y1 + 0.5 - d7) / (d11 / 2.0);
                  if (dx * dx + dy * dy < 1.0) {
                     for (int z1 = minZ; z1 <= maxZ; z1++) {
                        double dz = (z1 + 0.5 - d8) / (d10 / 2.0);
                        if (dx * dx + dy * dy + dz * dz < 1.0
                           && rand.nextFloat() * 25.0F < 1.0F
                           && world.func_147439_a(x1, y1, z1).isReplaceableOreGen(world, x1, y1, z1, this.terrainBlock)) {
                           world.func_147465_d(x1, y1, z1, this.genBlock, this.genMeta, 2);
                        }
                     }
                  }
               }
            }
         }
      }

      return true;
   }
}
