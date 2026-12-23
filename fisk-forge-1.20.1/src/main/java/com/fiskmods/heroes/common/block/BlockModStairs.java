package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;

public class BlockModStairs extends StairBlock {
   public BlockModStairs(Block block, int metadata) {
      super(block, metadata);
      this.useNeighborBrightness = true;
   }
}
