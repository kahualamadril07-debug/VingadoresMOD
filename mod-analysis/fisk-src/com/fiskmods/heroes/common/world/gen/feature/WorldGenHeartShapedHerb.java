package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHWorldConfig;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenHeartShapedHerb extends WorldGenerator {
   public WorldGenHeartShapedHerb() {
   }

   public boolean func_76484_a(World world, Random rand, int x, int y, int z) {
      boolean flag = false;

      for (int l = 0; l < SHWorldConfig.heartShapedHerbSize; l++) {
         int x1 = x + rand.nextInt(8) - rand.nextInt(8);
         int y1 = y + rand.nextInt(4) - rand.nextInt(4);
         int z1 = z + rand.nextInt(8) - rand.nextInt(8);
         Block block;
         if ((world.func_147437_c(x1, y1, z1) || (block = world.func_147439_a(x1, y1, z1)).isReplaceable(world, x1, y1, z1) || block == Blocks.field_150329_H)
            && ((block = world.func_147439_a(x1, y1 - 1, z1)) == Blocks.field_150349_c || block == Blocks.field_150346_d)) {
            this.func_150516_a(world, x1, y1, z1, ModBlocks.heartShapedHerb, 6);
            flag = true;
         }
      }

      return flag;
   }
}
