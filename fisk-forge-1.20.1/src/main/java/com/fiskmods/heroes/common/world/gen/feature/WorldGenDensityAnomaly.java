package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.Vectors;
import java.util.Random;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;

public class WorldGenDensityAnomaly extends WorldGenerator {
   public final boolean isNegative;

   public WorldGenDensityAnomaly(boolean negative) {
      this.isNegative = negative;
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      try {
         int radius = Mth.getRandomIntegerInRange(rand, 8, 12);
         y = Mth.clamp_int(y, radius + 2, world.getHeight() - radius - 2);
         Vec3 center = Vec3.createVectorHelper(x + 0.5, y + 0.5, z + 0.5);

         for (int i = -radius; i <= radius; i++) {
            for (int j = -radius; j <= radius; j++) {
               for (int k = -radius; k <= radius; k++) {
                  double layer = center.distanceTo(center.addVector(i, j, k));
                  if (layer < radius) {
                     world.setBlock(x + i, y + j, z + k, Blocks.air, 0, 2);
                  }
               }
            }
         }

         for (int i = 0; i < 4 || i < 8 && rand.nextInt(3) > 0; i++) {
            Vec3 prev = Vec3.createVectorHelper(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).normalize();

            for (int j = 0; j < radius * 2; j++) {
               float f = 20.0F;
               Vec3 v = prev.normalize();
               v.rotateAroundX((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               v.rotateAroundY((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               v.rotateAroundZ((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               int x1 = x + Mth.floor_double(prev.xCoord + 0.5);
               int y1 = y + Mth.floor_double(prev.yCoord + 0.5);
               int z1 = z + Mth.floor_double(prev.zCoord + 0.5);
               if (world.getBlock(x1, y1, z1) == ModBlocks.quantumMatter) {
                  break;
               }

               world.setBlock(x1, y1, z1, ModBlocks.unstableQuantumMatter, this.isNegative ? rand.nextInt(2) : 2, 2);
               prev = Vectors.add(prev, v);
            }
         }

         boolean flag = false;
         if (this.isNegative) {
            flag = world.setBlock(x, y, z, ModBlocks.densityAnomaly, BlockDensityAnomaly.CoreType.NEGATIVE.ordinal(), 2);
         } else {
            flag = world.setBlock(x, y, z, ModBlocks.densityAnomaly, 0, 2);
         }

         if (flag && world.getTileEntity(x, y, z) instanceof TileEntityDensityAnomaly) {
            TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.getTileEntity(x, y, z);
            tile.setGravity(this.isNegative ? -0.5F : 1.0F);
            tile.setRange(radius);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      return true;
   }
}
