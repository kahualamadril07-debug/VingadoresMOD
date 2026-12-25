package com.fiskmods.heroes.common.compat.block;

import net.minecraft.world.level.block.Block;

/** Stub fiel de net.minecraft.block.BlockIce (1.7.10) — virou IceBlock no 1.20.1. */
public class BlockIce extends Block {
   public BlockIce() {
      super(Block.Properties.of(net.minecraft.world.level.block.Blocks.ICE.defaultBlockState().getBlock().properties()));
   }
   protected boolean canSilkHarvest() { return true; }
}
