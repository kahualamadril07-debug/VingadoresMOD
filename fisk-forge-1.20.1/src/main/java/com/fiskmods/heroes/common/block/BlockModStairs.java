package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockStairs;

public class BlockModStairs extends BlockStairs {
   public BlockModStairs(Block block, int metadata) {
      super(block, metadata);
      this.useNeighborBrightness = true;
   }
}
