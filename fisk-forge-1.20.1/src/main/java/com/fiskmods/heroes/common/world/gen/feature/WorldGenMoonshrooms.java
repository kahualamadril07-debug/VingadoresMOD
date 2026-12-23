package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenerator;

public class WorldGenMoonshrooms extends WorldGenerator {
   private Block genBlock;

   public WorldGenMoonshrooms(Block block) {
      this.genBlock = block;
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      for (int i = 0; i < 32; i++) {
         int x1 = x + rand.nextInt(8) - rand.nextInt(8);
         int y1 = y + rand.nextInt(4) - rand.nextInt(4);
         int z1 = z + rand.nextInt(8) - rand.nextInt(8);
         if (world.isAirBlock(x1, y1, z1) && (!world.provider.hasNoSky || y1 < 255) && this.genBlock.canBlockStay(world, x1, y1, z1)) {
            world.setBlock(x1, y1, z1, this.genBlock, rand.nextInt(5), 2);
         }
      }

      return true;
   }
}
