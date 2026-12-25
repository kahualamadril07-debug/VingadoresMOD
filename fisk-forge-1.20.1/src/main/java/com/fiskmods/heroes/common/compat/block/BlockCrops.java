package com.fiskmods.heroes.common.compat.block;

import net.minecraft.world.level.block.Block;

/** Stub fiel de net.minecraft.block.BlockCrops (1.7.10). */
public class BlockCrops extends Block {
   public BlockCrops() {
      super(Block.Properties.of(net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState().getBlock().properties()));
   }
   protected Object getSeedItem() { return net.minecraft.world.item.Items.WHEAT_SEEDS; }
   protected Object getCropItem() { return net.minecraft.world.item.Items.WHEAT; }
   protected int getBoneMealAgeIncrease(Object world) { return 0; }
}
