package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;

public class WorldGenQuantumMatter extends WorldGenerator {
   private Block generatedBlock;
   private int numberOfBlocks;
   private int mineableBlockMeta;

   public WorldGenQuantumMatter(Block block, int number) {
      this.generatedBlock = block;
      this.numberOfBlocks = number;
   }

   public WorldGenQuantumMatter(Block block, int meta, int number) {
      this(block, number);
      this.mineableBlockMeta = meta;
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      float f = rand.nextFloat() * (float) Math.PI;
      double d0 = x + 8 + Mth.sin(f) * this.numberOfBlocks / 8.0F;
      double d1 = x + 8 - Mth.sin(f) * this.numberOfBlocks / 8.0F;
      double d2 = z + 8 + Mth.cos(f) * this.numberOfBlocks / 8.0F;
      double d3 = z + 8 - Mth.cos(f) * this.numberOfBlocks / 8.0F;
      double d4 = y + rand.nextInt(3) - 2;
      double d5 = y + rand.nextInt(3) - 2;
      int i = 0;

      for (int l = 0; l <= this.numberOfBlocks; l++) {
         double d6 = d0 + (d1 - d0) * l / this.numberOfBlocks;
         double d7 = d4 + (d5 - d4) * l / this.numberOfBlocks;
         double d8 = d2 + (d3 - d2) * l / this.numberOfBlocks;
         double d9 = rand.nextDouble() * this.numberOfBlocks / 16.0;
         double d10 = (Mth.sin(l * (float) Math.PI / this.numberOfBlocks) + 1.0F) * d9 + 1.0;
         double d11 = (Mth.sin(l * (float) Math.PI / this.numberOfBlocks) + 1.0F) * d9 + 1.0;
         int i1 = Mth.floor_double(d6 - d10 / 2.0);
         int j1 = Mth.floor_double(d7 - d11 / 2.0);
         int k1 = Mth.floor_double(d8 - d10 / 2.0);
         int l1 = Mth.floor_double(d6 + d10 / 2.0);
         int i2 = Mth.floor_double(d7 + d11 / 2.0);
         int j2 = Mth.floor_double(d8 + d10 / 2.0);

         for (int k2 = i1; k2 <= l1; k2++) {
            double d12 = (k2 + 0.5 - d6) / (d10 / 2.0);
            if (d12 * d12 < 1.0) {
               for (int l2 = j1; l2 <= i2; l2++) {
                  double d13 = (l2 + 0.5 - d7) / (d11 / 2.0);
                  if (d12 * d12 + d13 * d13 < 1.0) {
                     for (int i3 = k1; i3 <= j2; i3++) {
                        double d14 = (i3 + 0.5 - d8) / (d10 / 2.0);
                        if (d12 * d12 + d13 * d13 + d14 * d14 < 1.0
                           && world.getBlock(k2, l2 + i, i3).isReplaceableOreGen(world, k2, l2 + i, i3, ModBlocks.quantumMatter)) {
                           world.setBlock(k2, l2 + i, i3, this.generatedBlock, this.mineableBlockMeta, 2);
                           i++;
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
