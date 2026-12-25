package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.feature.Feature;

public class WorldGenMoonshrooms extends Feature {
   private Block genBlock;

   public WorldGenMoonshrooms(Block block) {
      this.genBlock = block;
   }

   public boolean generate(Level world, Random random, int x, int y, int z) {
      for (int i = 0; i < 32; i++) {
         int x1 = x + random.nextInt(8) - random.nextInt(8);
         int y1 = y + random.nextInt(4) - random.nextInt(4);
         int z1 = z + random.nextInt(8) - random.nextInt(8);
         if (world.isEmptyBlock(x1, y1, z1) && (!world.provider.hasNoSky || y1 < 255) && this.genBlock.canBlockStay(world, x1, y1, z1)) {
            world.setBlock(x1, y1, z1, this.genBlock, random.nextInt(5), 2);
         }
      }

      return true;
   }
}
