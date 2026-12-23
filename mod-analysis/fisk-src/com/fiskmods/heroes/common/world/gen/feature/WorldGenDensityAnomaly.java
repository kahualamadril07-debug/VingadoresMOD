package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.BlockDensityAnomaly;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDensityAnomaly;
import com.fiskmods.heroes.util.Vectors;
import java.util.Random;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenDensityAnomaly extends WorldGenerator {
   public final boolean isNegative;

   public WorldGenDensityAnomaly(boolean negative) {
      this.isNegative = negative;
   }

   public boolean func_76484_a(World world, Random rand, int x, int y, int z) {
      try {
         int radius = MathHelper.func_76136_a(rand, 8, 12);
         y = MathHelper.func_76125_a(y, radius + 2, world.func_72800_K() - radius - 2);
         Vec3 center = Vec3.func_72443_a(x + 0.5, y + 0.5, z + 0.5);

         for (int i = -radius; i <= radius; i++) {
            for (int j = -radius; j <= radius; j++) {
               for (int k = -radius; k <= radius; k++) {
                  double layer = center.func_72438_d(center.func_72441_c(i, j, k));
                  if (layer < radius) {
                     world.func_147465_d(x + i, y + j, z + k, Blocks.field_150350_a, 0, 2);
                  }
               }
            }
         }

         for (int i = 0; i < 4 || i < 8 && rand.nextInt(3) > 0; i++) {
            Vec3 prev = Vec3.func_72443_a(rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0, rand.nextDouble() * 2.0 - 1.0).func_72432_b();

            for (int j = 0; j < radius * 2; j++) {
               float f = 20.0F;
               Vec3 v = prev.func_72432_b();
               v.func_72440_a((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               v.func_72442_b((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               v.func_72446_c((float)Math.toRadians(rand.nextDouble() * 2.0 - 1.0) * f);
               int x1 = x + MathHelper.func_76128_c(prev.field_72450_a + 0.5);
               int y1 = y + MathHelper.func_76128_c(prev.field_72448_b + 0.5);
               int z1 = z + MathHelper.func_76128_c(prev.field_72449_c + 0.5);
               if (world.func_147439_a(x1, y1, z1) == ModBlocks.quantumMatter) {
                  break;
               }

               world.func_147465_d(x1, y1, z1, ModBlocks.unstableQuantumMatter, this.isNegative ? rand.nextInt(2) : 2, 2);
               prev = Vectors.add(prev, v);
            }
         }

         boolean flag = false;
         if (this.isNegative) {
            flag = world.func_147465_d(x, y, z, ModBlocks.densityAnomaly, BlockDensityAnomaly.CoreType.NEGATIVE.ordinal(), 2);
         } else {
            flag = world.func_147465_d(x, y, z, ModBlocks.densityAnomaly, 0, 2);
         }

         if (flag && world.func_147438_o(x, y, z) instanceof TileEntityDensityAnomaly) {
            TileEntityDensityAnomaly tile = (TileEntityDensityAnomaly)world.func_147438_o(x, y, z);
            tile.setGravity(this.isNegative ? -0.5F : 1.0F);
            tile.setRange(radius);
         }
      } catch (Exception e) {
         e.printStackTrace();
      }

      return true;
   }
}
