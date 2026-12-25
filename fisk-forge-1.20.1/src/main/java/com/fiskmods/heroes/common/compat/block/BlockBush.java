package com.fiskmods.heroes.common.compat.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Stub fiel de net.minecraft.block.BlockBush (1.7.10) — removida no 1.20.1. */
public class BlockBush extends Block {
   public BlockBush() {
      super(Block.Properties.of(net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState().getBlock() == null ? null : net.minecraft.world.level.block.Blocks.SHORT_GRASS.defaultBlockState().getBlock().properties()));
   }
   public BlockBush(net.minecraft.world.level.block.state.BlockBehaviour.Properties props) {
      super(props);
   }
   protected boolean canPlaceBlockOn(Object soil) { return true; }
   public boolean canBlockStay(Object world, int x, int y, int z) { return true; }
   public boolean canSurvive(Object world, int x, int y, int z) { return true; }
}
