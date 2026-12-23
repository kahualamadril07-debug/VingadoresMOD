package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.EnumSkyBlock;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenCrater extends WorldGenerator {
   private Block blockToGenerate;

   public WorldGenCrater(Block block) {
      this.blockToGenerate = block;
   }

   public boolean func_76484_a(World world, Random rand, int x, int y, int z) {
      x -= 8;
      z -= 8;

      while (y > 5 && world.func_147437_c(x, y, z)) {
         y--;
      }

      if (y <= 4) {
         return false;
      }

      y -= 4;
      boolean[] aboolean = new boolean[2048];
      int l = rand.nextInt(4) + 4;

      for (int i1 = 0; i1 < l; i1++) {
         double d0 = rand.nextDouble() * 6.0 + 3.0;
         double d1 = rand.nextDouble() * 4.0 + 2.0;
         double d2 = rand.nextDouble() * 6.0 + 3.0;
         double d3 = rand.nextDouble() * (16.0 - d0 - 2.0) + 1.0 + d0 / 2.0;
         double d4 = rand.nextDouble() * (8.0 - d1 - 4.0) + 2.0 + d1 / 2.0;
         double d5 = rand.nextDouble() * (16.0 - d2 - 2.0) + 1.0 + d2 / 2.0;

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
                  Material material = world.func_147439_a(x + var35, y + j1, z + j2).func_149688_o();
                  if (j1 >= 4 && material.func_76224_d()) {
                     return false;
                  }

                  if (j1 < 4 && !material.func_76220_a() && world.func_147439_a(x + var35, y + j1, z + j2) != this.blockToGenerate) {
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
                  world.func_147465_d(x + var36, y + j1, z + j2, j1 >= 4 ? Blocks.field_150350_a : this.blockToGenerate, 0, 2);
               }
            }
         }
      }

      for (int var37 = 0; var37 < 16; var37++) {
         for (int j2 = 0; j2 < 16; j2++) {
            for (int j1 = 4; j1 < 8; j1++) {
               if (aboolean[(var37 * 16 + j2) * 8 + j1]
                  && world.func_147439_a(x + var37, y + j1 - 1, z + j2) == Blocks.field_150346_d
                  && world.func_72972_b(EnumSkyBlock.Sky, x + var37, y + j1, z + j2) > 0) {
                  BiomeGenBase biomegenbase = world.func_72807_a(x + var37, z + j2);
                  if (biomegenbase.field_76752_A == Blocks.field_150391_bh) {
                     world.func_147465_d(x + var37, y + j1 - 1, z + j2, Blocks.field_150391_bh, 0, 2);
                  } else {
                     world.func_147465_d(x + var37, y + j1 - 1, z + j2, Blocks.field_150349_c, 0, 2);
                  }
               }
            }
         }
      }

      if (this.blockToGenerate.func_149688_o() == Material.field_151587_i) {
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
                  if (flag && (j1 < 4 || rand.nextInt(2) != 0) && world.func_147439_a(x + var38, y + j1, z + j2).func_149688_o().func_76220_a()) {
                     world.func_147465_d(x + var38, y + j1, z + j2, Blocks.field_150348_b, 0, 2);
                  }
               }
            }
         }
      }

      if (this.blockToGenerate.func_149688_o() == Material.field_151586_h) {
         for (int var39 = 0; var39 < 16; var39++) {
            for (int j2 = 0; j2 < 16; j2++) {
               byte b0 = 4;
               if (world.func_72884_u(x + var39, y + b0, z + j2)) {
                  world.func_147465_d(x + var39, y + b0, z + j2, Blocks.field_150432_aD, 0, 2);
               }
            }
         }
      }

      return true;
   }
}
