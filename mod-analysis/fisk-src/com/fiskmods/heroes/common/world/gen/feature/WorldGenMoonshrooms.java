package com.fiskmods.heroes.common.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class WorldGenMoonshrooms extends WorldGenerator {
   private Block genBlock;

   public WorldGenMoonshrooms(Block block) {
      this.genBlock = block;
   }

   public boolean func_76484_a(World world, Random rand, int x, int y, int z) {
      for (int i = 0; i < 32; i++) {
         int x1 = x + rand.nextInt(8) - rand.nextInt(8);
         int y1 = y + rand.nextInt(4) - rand.nextInt(4);
         int z1 = z + rand.nextInt(8) - rand.nextInt(8);
         if (world.func_147437_c(x1, y1, z1) && (!world.field_73011_w.field_76576_e || y1 < 255) && this.genBlock.func_149718_j(world, x1, y1, z1)) {
            world.func_147465_d(x1, y1, z1, this.genBlock, rand.nextInt(5), 2);
         }
      }

      return true;
   }
}
