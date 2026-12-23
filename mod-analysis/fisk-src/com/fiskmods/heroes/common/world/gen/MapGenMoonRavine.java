package com.fiskmods.heroes.common.world.gen;

import com.fiskmods.heroes.common.block.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.MapGenBase;

public class MapGenMoonRavine extends MapGenBase {
   private float[] floatArray = new float[1024];

   public MapGenMoonRavine() {
   }

   protected void func_151540_a(
      long seed,
      int chunkX,
      int chunkZ,
      Block[] blocks,
      double startX,
      double startY,
      double startZ,
      float width,
      float yaw,
      float pitch,
      int p_151540_15_,
      int p_151540_16_,
      double depth
   ) {
      Random random = new Random(seed);
      double d4 = chunkX * 16 + 8;
      double d5 = chunkZ * 16 + 8;
      float f3 = 0.0F;
      float f4 = 0.0F;
      if (p_151540_16_ <= 0) {
         int j1 = this.field_75040_a * 16 - 16;
         p_151540_16_ = j1 - random.nextInt(j1 / 4);
      }

      boolean flag1 = false;
      if (p_151540_15_ == -1) {
         p_151540_15_ = p_151540_16_ / 2;
         flag1 = true;
      }

      float f5 = 1.0F;

      for (int k1 = 0; k1 < 256; k1++) {
         if (k1 == 0 || random.nextInt(3) == 0) {
            f5 = 1.0F + random.nextFloat() * random.nextFloat() * 1.0F;
         }

         this.floatArray[k1] = f5 * f5;
      }

      for (; p_151540_15_ < p_151540_16_; p_151540_15_++) {
         double d12 = 1.5 + MathHelper.func_76126_a(p_151540_15_ * (float) Math.PI / p_151540_16_) * width * 1.0F;
         double d6 = d12 * depth;
         d12 *= random.nextFloat() * 0.25 + 0.75;
         d6 *= random.nextFloat() * 0.25 + 0.75;
         float cosPitch = MathHelper.func_76134_b(pitch);
         float sinPitch = MathHelper.func_76126_a(pitch);
         startX += MathHelper.func_76134_b(yaw) * cosPitch;
         startY += sinPitch;
         startZ += MathHelper.func_76126_a(yaw) * cosPitch;
         pitch *= 0.7F;
         pitch += f4 * 0.05F;
         yaw += f3 * 0.05F;
         f4 *= 0.8F;
         f3 *= 0.5F;
         f4 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 2.0F;
         f3 += (random.nextFloat() - random.nextFloat()) * random.nextFloat() * 4.0F;
         if (flag1 || random.nextInt(4) != 0) {
            double d7 = startX - d4;
            double d8 = startZ - d5;
            double d9 = p_151540_16_ - p_151540_15_;
            double d10 = width + 2.0F + 16.0F;
            if (d7 * d7 + d8 * d8 - d9 * d9 > d10 * d10) {
               return;
            }

            if (startX >= d4 - 16.0 - d12 * 2.0 && startZ >= d5 - 16.0 - d12 * 2.0 && startX <= d4 + 16.0 + d12 * 2.0 && startZ <= d5 + 16.0 + d12 * 2.0) {
               int minX = MathHelper.func_76128_c(startX - d12) - chunkX * 16 - 1;
               int maxX = MathHelper.func_76128_c(startX + d12) - chunkX * 16 + 1;
               int minY = MathHelper.func_76128_c(startY - d6) - 1;
               int maxY = MathHelper.func_76128_c(startY + d6) + 1;
               int minZ = MathHelper.func_76128_c(startZ - d12) - chunkZ * 16 - 1;
               int maxZ = MathHelper.func_76128_c(startZ + d12) - chunkZ * 16 + 1;
               if (minX < 0) {
                  minX = 0;
               }

               if (maxX > 16) {
                  maxX = 16;
               }

               if (minY < 1) {
                  minY = 1;
               }

               if (maxY > 248) {
                  maxY = 248;
               }

               if (minZ < 0) {
                  minZ = 0;
               }

               if (maxZ > 16) {
                  maxZ = 16;
               }

               boolean flag2 = false;

               for (int k2 = minX; !flag2 && k2 < maxX; k2++) {
                  for (int l2 = minZ; !flag2 && l2 < maxZ; l2++) {
                     for (int i3 = maxY + 1; !flag2 && i3 >= minY - 1; i3--) {
                        int j3 = (k2 * 16 + l2) * 256 + i3;
                        if (i3 >= 0 && i3 < 256) {
                           Block block = blocks[j3];
                           if (this.isOceanBlock(blocks, j3, k2, i3, l2, chunkX, chunkZ)) {
                              flag2 = true;
                           }

                           if (i3 != minY - 1 && k2 != minX && k2 != maxX - 1 && l2 != minZ && l2 != maxZ - 1) {
                              i3 = minY;
                           }
                        }
                     }
                  }
               }

               if (!flag2) {
                  for (int x = minX; x < maxX; x++) {
                     double d13 = (x + chunkX * 16 + 0.5 - startX) / d12;

                     for (int z = minZ; z < maxZ; z++) {
                        double d14 = (z + chunkZ * 16 + 0.5 - startZ) / d12;
                        int index = (x * 16 + z) * 256 + maxY;
                        boolean flag = false;
                        if (d13 * d13 + d14 * d14 < 1.0) {
                           for (int y = maxY - 1; y >= minY; y--) {
                              double d11 = (y + 0.5 - startY) / d6;
                              double limit = 1.0F - Math.min((y - 5) / 48.0F, 1.0F);
                              if ((d13 * d13 + d14 * d14) * this.floatArray[y] + d11 * d11 / 6.0 < 1.0 - limit * limit) {
                                 Block block1 = blocks[index];
                                 if (this.isTopBlock(blocks, index, x, y, z, chunkX, chunkZ)) {
                                    flag = true;
                                 }

                                 this.digBlock(blocks, index, x, y, z, chunkX, chunkZ, flag);
                              }

                              index--;
                           }
                        }
                     }
                  }

                  if (flag1) {
                     break;
                  }
               }
            }
         }
      }
   }

   protected void func_151538_a(World world, int chunkX, int chunkZ, int p_151538_4_, int p_151538_5_, Block[] blocks) {
      if (this.field_75038_b.nextInt(200) == 0) {
         double x = chunkX * 16 + this.field_75038_b.nextInt(16);
         double y = this.field_75038_b.nextInt(this.field_75038_b.nextInt(90) + 8) + 40;
         double z = chunkZ * 16 + this.field_75038_b.nextInt(16);
         byte b0 = 1;

         for (int i1 = 0; i1 < b0; i1++) {
            float f = this.field_75038_b.nextFloat() * (float) Math.PI * 2.0F;
            float f1 = (this.field_75038_b.nextFloat() - 0.5F) * 2.0F / 8.0F;
            float width = (this.field_75038_b.nextFloat() * 2.0F + this.field_75038_b.nextFloat()) * 2.0F;
            this.func_151540_a(this.field_75038_b.nextLong(), p_151538_4_, p_151538_5_, blocks, x, y, z, width, f, f1, 0, 0, 64.0);
         }
      }
   }

   protected boolean isOceanBlock(Block[] data, int index, int x, int y, int z, int chunkX, int chunkZ) {
      return data[index] == Blocks.field_150355_j || data[index] == Blocks.field_150358_i;
   }

   private boolean isExceptionBiome(BiomeGenBase biome) {
      if (biome == BiomeGenBase.field_76789_p) {
         return true;
      } else {
         return biome == BiomeGenBase.field_76787_r ? true : biome == BiomeGenBase.field_76769_d;
      }
   }

   private boolean isTopBlock(Block[] data, int index, int x, int y, int z, int chunkX, int chunkZ) {
      BiomeGenBase biome = this.field_75039_c.func_72807_a(x + chunkX * 16, z + chunkZ * 16);
      return this.isExceptionBiome(biome) ? data[index] == Blocks.field_150349_c : data[index] == biome.field_76752_A;
   }

   protected void digBlock(Block[] data, int index, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop) {
      BiomeGenBase biome = this.field_75039_c.func_72807_a(x + chunkX * 16, z + chunkZ * 16);
      Block top = (Block)(this.isExceptionBiome(biome) ? Blocks.field_150349_c : biome.field_76752_A);
      Block filler = this.isExceptionBiome(biome) ? Blocks.field_150346_d : biome.field_76753_B;
      Block block = data[index];
      if ((block == ModBlocks.lunarRock || block == filler || block == top) && y > 5) {
         data[index] = null;
         if (foundTop && data[index - 1] == filler) {
            data[index - 1] = top;
         }
      }
   }
}
