package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHWorldConfig;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;

public class WorldGenHeartShapedHerb extends WorldGenerator {
   public WorldGenHeartShapedHerb() {
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      boolean flag = false;

      for (int l = 0; l < SHWorldConfig.heartShapedHerbSize; l++) {
         int x1 = x + rand.nextInt(8) - rand.nextInt(8);
         int y1 = y + rand.nextInt(4) - rand.nextInt(4);
         int z1 = z + rand.nextInt(8) - rand.nextInt(8);
         Block block;
         if ((world.isAirBlock(x1, y1, z1) || (block = world.getBlock(x1, y1, z1)).isReplaceable(world, x1, y1, z1) || block == Blocks.tallgrass)
            && ((block = world.getBlock(x1, y1 - 1, z1)) == Blocks.grass || block == Blocks.dirt)) {
            this.setBlockAndNotifyAdequately(world, x1, y1, z1, ModBlocks.heartShapedHerb, 6);
            flag = true;
         }
      }

      return flag;
   }
}
