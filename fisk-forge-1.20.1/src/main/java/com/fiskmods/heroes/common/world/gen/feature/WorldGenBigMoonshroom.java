package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;

public class WorldGenBigMoonshroom extends WorldGenerator {
   public WorldGenBigMoonshroom() {
      super(true);
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      int height = rand.nextInt(3) + 4;
      boolean flag = true;
      if (y >= 1 && y + height + 1 < 256) {
         for (int y1 = y; y1 <= y + 1 + height; y1++) {
            int r = 3;
            if (y1 <= y + 3) {
               r = 0;
            }

            for (int x1 = x - r; x1 <= x + r && flag; x1++) {
               for (int z1 = z - r; z1 <= z + r && flag; z1++) {
                  if (y1 >= 0 && y1 < 256) {
                     Block block = world.getBlock(x1, y1, z1);
                     if (!block.isAir(world, x1, y1, z1) && !block.isLeaves(world, x1, y1, z1)) {
                        flag = false;
                     }
                  } else {
                     flag = false;
                  }
               }
            }
         }

         if (flag) {
            Block soil = world.getBlock(x, y - 1, z);
            if (soil == ModBlocks.lunarRock || soil == ModBlocks.compactedLunarSoil || soil == ModBlocks.lunarSoil) {
               int capStart = y + height - 1;

               for (int y1 = capStart; y1 <= y + height; y1++) {
                  int r = y1 < y + height ? 3 : 2;

                  for (int x1 = x - r; x1 <= x + r; x1++) {
                     for (int z1 = z - r; z1 <= z + r; z1++) {
                        int i = 0;
                        if (x1 == x - r) {
                           i++;
                        }

                        if (x1 == x + r) {
                           i++;
                        }

                        if (z1 == z - r) {
                           i++;
                        }

                        if (z1 == z + r) {
                           i++;
                        }

                        if (i < 2 && world.getBlock(x1, y1, z1).canBeReplacedByLeaves(world, x1, y1, z1)) {
                           this.setBlockAndNotifyAdequately(world, x1, y1, z1, ModBlocks.moonshroomCap, 0);
                        }
                     }
                  }
               }

               for (int i = 0; i < height; i++) {
                  Block block = world.getBlock(x, y + i, z);
                  if (block.canBeReplacedByLeaves(world, x, y + i, z)) {
                     this.setBlockAndNotifyAdequately(world, x, y + i, z, ModBlocks.moonshroomStem, 0);
                  }
               }

               return true;
            }
         }
      }

      return false;
   }
}
