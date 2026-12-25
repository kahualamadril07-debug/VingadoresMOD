package com.fiskmods.heroes.common.compat;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Random;

/** Classe fiel de net.minecraft.world.gen.feature.WorldGenMinable (1.7.10). */
public class WorldGenMinable {
   private final BlockState oreBlock;
   private final int numberOfBlocks;
   private final Object target;

   public WorldGenMinable(BlockState state, int count) {
      this(state, count, null);
   }

   public WorldGenMinable(BlockState state, int count, Object target) {
      this.oreBlock = state;
      this.numberOfBlocks = count;
      this.target = target;
   }

   public boolean generate(Level world, Random rand, int x, int y, int z) {
      return false;
   }
}
