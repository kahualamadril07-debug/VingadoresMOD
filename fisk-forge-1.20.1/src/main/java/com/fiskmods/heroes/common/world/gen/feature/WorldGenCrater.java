package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.compat.Material;
import net.minecraft.world.level.block.Blocks;
import com.fiskmods.heroes.common.compat.EnumSkyBlock;
import net.minecraft.world.level.Level;
import com.fiskmods.heroes.common.compat.BiomeGenBase;
import net.minecraft.world.level.levelgen.feature.Feature;

public class WorldGenCrater extends Feature {
   private Block blockToGenerate;

   public WorldGenCrater(Block block) {
      this.blockToGenerate = block;
   }

   public boolean generate(Level world, Random random, int x, int y, int z) {
      x -= 8;
      z -= 8;

      while (y > 5 && world.isEmptyBlock(x, y, z)) {
         y--;
      }

      if (y <= 4) {
         return false;
      }

      y -= 4;
      boolean[] aboolean = new boolean[2048];
      int l = random.nextInt(4) + 4;

      for (int i1 = 0; i1 < l; i1++) {
         double d0 = random.nextDouble() * 6.0 + 3.0;
         double d1 = random.nextDouble() * 4.0 + 2.0;
         double d2 = random.nextDouble() * 6.0 + 3.0;
         double d3 = random.nextDouble() * (16.0 - d0 - 2.0) + 1.0 + d0 / 2.0;
         double d4 = random.nextDouble() * (8.0 - d1 - 4.0) + 2.0 + d1 / 2.0;
         double d5 = random.nextDouble() * (16.0 - d2 - 2.0) + 1.0 + d2 / 2.0;

         for (int k1 = 1; k1 < 15; k1++) {
            for (int l1 = 1; l1 < 15; l1++) {
               for (int i2 = 1; i2 < 7; i2++) {
                  double d6 = (k1 - d3) / (d0 / 2.0);
                  double d7 = (i2 - d4) / (d1 / 2.0);
                  double d8 = (l1 - d5) / (d2 / 2.0);
                  double d9 = d6 * d6 + d7 * d7 + d8 * d8;
                  if (d9 < 1.0) {
                     aboolean[(k1 * 16 + l1) * 8 + i2] = true;
                  }
               }
            }
         }
      }

      for (int var35 = 0; var35 < 16; var35++) {
         for (int j2 = 0; j2 < 16; j2++) {
            for (int j1 = 0; j1 < 8; j1++) {
               boolean flag = !aboolean[(var35 * 16 + j2) * 8 + j1]
                  && (
                     var35 < 15 && aboolean[((var35 + 1) * 16 + j2) * 8 + j1]
                        || var35 > 0 && aboolean[((var35 - 1) * 16 + j2) * 8 + j1]
                        || j2 < 15 && aboolean[(var35 * 16 + j2 + 1) * 8 + j1]
                        || j2 > 0 && aboolean[(var35 * 16 + j2 - 1) * 8 + j1]
                        || j1 < 7 && aboolean[(var35 * 16 + j2) * 8 + j1 + 1]
                        || j1 > 0 && aboolean[(var35 * 16 + j2) * 8 + j1 - 1]
                  );
               if (flag) {
                  Material material = world.getBlockState(x + var35, y + j1, z + j2).defaultBlockState();
                  if (j1 >= 4 && material.isLiquid()) {
                     return false;
                  }

                  if (j1 < 4 && !material.isSolid() && world.getBlockState(x + var35, y + j1, z + j2) != this.blockToGenerate) {
                     return false;
                  }
               }
            }
         }
      }

      for (int var36 = 0; var36 < 16; var36++) {
         for (int j2 = 0; j2 < 16; j2++) {
            for (int j1 = 0; j1 < 8; j1++) {
               if (aboolean[(var36 * 16 + j2) * 8 + j1]) {
                  world.setBlock(x + var36, y + j1, z + j2, j1 >= 4 ? Blocks.air : this.blockToGenerate, 0, 2);
               }
            }
         }
      }

      for (int var37 = 0; var37 < 16; var37++) {
         for (int j2 = 0; j2 < 16; j2++) {
            for (int j1 = 4; j1 < 8; j1++) {
               if (aboolean[(var37 * 16 + j2) * 8 + j1]
                  && world.getBlockState(x + var37, y + j1 - 1, z + j2) == Blocks.dirt
                  && world.getSavedLightValue(EnumSkyBlock.Sky, x + var37, y + j1, z + j2) > 0) {
                  BiomeGenBase biomegenbase = world.getBiomeGenForCoords(x + var37, z + j2);
                  if (biomegenbase.topBlock == Blocks.mycelium) {
                     world.setBlock(x + var37, y + j1 - 1, z + j2, Blocks.mycelium, 0, 2);
                  } else {
                     world.setBlock(x + var37, y + j1 - 1, z + j2, Blocks.grass, 0, 2);
                  }
               }
            }
         }
      }

      if (this.blockToGenerate.defaultBlockState() == Material.lava) {
         for (int var38 = 0; var38 < 16; var38++) {
            for (int j2 = 0; j2 < 16; j2++) {
               for (int j1 = 0; j1 < 8; j1++) {
                  boolean flag = !aboolean[(var38 * 16 + j2) * 8 + j1]
                     && (
                        var38 < 15 && aboolean[((var38 + 1) * 16 + j2) * 8 + j1]
                           || var38 > 0 && aboolean[((var38 - 1) * 16 + j2) * 8 + j1]
                           || j2 < 15 && aboolean[(var38 * 16 + j2 + 1) * 8 + j1]
                           || j2 > 0 && aboolean[(var38 * 16 + j2 - 1) * 8 + j1]
                           || j1 < 7 && aboolean[(var38 * 16 + j2) * 8 + j1 + 1]
                           || j1 > 0 && aboolean[(var38 * 16 + j2) * 8 + j1 - 1]
                     );
                  if (flag && (j1 < 4 || random.nextInt(2) != 0) && world.getBlockState(x + var38, y + j1, z + j2).defaultBlockState().isSolid()) {
                     world.setBlock(x + var38, y + j1, z + j2, Blocks.stone, 0, 2);
                  }
               }
            }
         }
      }

      if (this.blockToGenerate.defaultBlockState() == Material.water) {
         for (int var39 = 0; var39 < 16; var39++) {
            for (int j2 = 0; j2 < 16; j2++) {
               byte b0 = 4;
               if (world.isBlockFreezable(x + var39, y + b0, z + j2)) {
                  world.setBlock(x + var39, y + b0, z + j2, Blocks.ice, 0, 2);
               }
            }
         }
      }

      return true;
   }
}
