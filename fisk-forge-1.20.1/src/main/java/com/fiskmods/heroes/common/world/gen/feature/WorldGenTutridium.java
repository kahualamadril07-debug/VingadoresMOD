package com.fiskmods.heroes.common.world.gen.feature;

import com.fiskmods.heroes.common.block.ModBlocks;
import java.util.Random;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.level.Level;
import net.minecraft.world.level.level.levelgen.feature.WorldGenMinable;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class WorldGenTutridium extends WorldGenMinable {
   private Block ore;

   public WorldGenTutridium(Block block) {
      super(block, 1);
      this.ore = block;
   }

   private void generate(Level world, Random rand, int cx, int cz, int x, int y, int z, int depth, Block block) {
      if (x >= cx && x < cx + 16 && z >= cz && z < cz + 16 && world.getBlock(x, y, z).isReplaceableOreGen(world, x, y, z, Blocks.stone)) {
         if (block == this.ore || rand.nextInt(4) == 0) {
            world.setBlock(x, y, z, block, 0, 2);
         }

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (depth < rand.nextFloat() * 1.5F) {
               this.generate(world, rand, cx, cz, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, depth + 1, ModBlocks.tutridiumStone);
            }
         }
      }
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      this.generate(world, rand, (x >> 4) * 16, (z >> 4) * 16, x, y, z, 0, this.ore);
      return true;
   }
}
