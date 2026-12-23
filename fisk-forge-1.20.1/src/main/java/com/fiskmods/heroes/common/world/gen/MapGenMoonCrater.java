package com.fiskmods.heroes.common.world.gen;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.MapGenBase;

public class MapGenMoonCrater extends MapGenBase {
   public MapGenMoonCrater() {
   }

   protected void generate(
      long seed,
      int chunkX,
      int chunkZ,
      Block[] blocks,
      double startX,
      double startY,
      double startZ,
      float size,
      float yaw,
      float pitch,
      int arg0,
      int arg1,
      double heightRatio
   ) {
      double centerX = chunkX * 16 + 8;
      double centerZ = chunkZ * 16 + 8;
      float f3 = 0.0F;
      float f4 = 0.0F;
      Random rand = new Random(seed);
      if (arg1 <= 0) {
         int j1 = this.range * 16 - 16;
         arg1 = j1 - rand.nextInt(j1 / 4);
      }

      boolean flag2 = false;
      if (arg0 == -1) {
         arg0 = arg1 / 2;
         flag2 = true;
      }

      double width = 1.5 + Mth.sin(arg0 * (float) Math.PI / arg1) * size * 1.0F;
      double height = width * heightRatio;
      double distX = startX - centerX;
      double distZ = startZ - centerZ;
      double d10 = arg1 - arg0;
      double radius = size + 2.0F + 16.0F;
      if (!(distX * distX + distZ * distZ - d10 * d10 > radius * radius)) {
         if (startX >= centerX - 16.0 - width * 2.0
            && startZ >= centerZ - 16.0 - width * 2.0
            && startX <= centerX + 16.0 + width * 2.0
            && startZ <= centerZ + 16.0 + width * 2.0) {
            int minX = Math.max(Mth.floor_double(startX - width) - chunkX * 16 - 1, 0);
            int maxX = Math.min(Mth.floor_double(startX + width) - chunkX * 16 + 1, 16);
            int minY = Math.max(Mth.floor_double(startY - height) - 1, 1);
            int maxY = Math.min(Mth.floor_double(startY + height) + 1, 248);
            int minZ = Math.max(Mth.floor_double(startZ - width) - chunkZ * 16 - 1, 0);
            int maxZ = Math.min(Mth.floor_double(startZ + width) - chunkZ * 16 + 1, 16);

            for (int x = minX; x < maxX; x++) {
               double dx = (x + chunkX * 16 + 0.5 - startX) / width;

               for (int z = minZ; z < maxZ; z++) {
                  double dz = (z + chunkZ * 16 + 0.5 - startZ) / width;
                  int index = (x * 16 + z) * 256 + minY;
                  boolean foundTop = false;
                  if (dx * dx + dz * dz < 1.0) {
                     for (int y = minY; y < maxY; y++) {
                        double dy = (y + 0.5 - startY) / height;
                        if (dy >= dx * dx + dz * dz) {
                           for (int max = Math.min(minY + (maxY - minY) * 2, 248); y < max; y++) {
                              blocks[index] = Blocks.air;
                              index++;
                           }
                           break;
                        }

                        index++;
                     }
                  }
               }
            }
         }
      }
   }

   protected void func_151538_a(Level world, int cX, int cZ, int chunkX, int chunkZ, Block[] blocks) {
      if (this.rand.nextInt(500) == 0) {
         float size = 32.0F + this.rand.nextFloat() * 128.0F;
         double x = cX * 16 + this.rand.nextInt(16);
         double z = cZ * 16 + this.rand.nextInt(16);
         double y = 100 - this.rand.nextInt((int)(size / 6.0F));
         int k1 = 1;
         this.generate(this.rand.nextLong(), chunkX, chunkZ, blocks, x, y, z, size, 0.0F, 0.0F, -1, -1, 0.125 + this.rand.nextDouble() / 4.0);
      }
   }
}
