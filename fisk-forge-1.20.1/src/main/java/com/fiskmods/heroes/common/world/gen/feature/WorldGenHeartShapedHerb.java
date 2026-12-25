package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHWorldConfig;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;

public class WorldGenHeartShapedHerb extends Feature {
   public WorldGenHeartShapedHerb() {
   }

   public boolean generate(Level world, Random random, int x, int y, int z) {
      boolean flag = false;

      for (int l = 0; l < SHWorldConfig.heartShapedHerbSize; l++) {
         int x1 = x + random.nextInt(8) - random.nextInt(8);
         int y1 = y + random.nextInt(4) - random.nextInt(4);
         int z1 = z + random.nextInt(8) - random.nextInt(8);
         Block block;
         if ((world.isEmptyBlock(x1, y1, z1) || (block = world.getBlockState(x1, y1, z1)).canBeReplaced(world, x1, y1, z1) || block == Blocks.tallgrass)
            && ((block = world.getBlockState(x1, y1 - 1, z1)) == Blocks.grass || block == Blocks.dirt)) {
            this.setBlockAndNotifyAdequately(world, x1, y1, z1, ModBlocks.heartShapedHerb, 6);
            flag = true;
         }
      }

      return flag;
   }
}
