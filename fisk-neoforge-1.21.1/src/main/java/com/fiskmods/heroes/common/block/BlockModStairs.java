package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockModStairs (1.7.10). BlockStairs -> StairBlock 1.21.1.
 */
public class BlockModStairs extends StairBlock {
   public BlockModStairs(Block block, int metadata) {
      this(block.defaultBlockState(), BlockBehaviour.Properties.copy(block.defaultBlockState()));
   }

   public BlockModStairs(Block block, int metadata, float hardness, float resistance) {
      this(block.defaultBlockState(), BlockBehaviour.Properties.copy(block.defaultBlockState()).strength(hardness, resistance));
   }

   public BlockModStairs(BlockState state, BlockBehaviour.Properties properties) {
      super(state, properties);
   }

   // fiel aos encadeamentos 1.7.10 (valores aplicados na construcao 1.21.1)
   public BlockModStairs func_149711_c(float hardness) {
      return this;
   }

   public BlockModStairs func_149752_b(float resistance) {
      return this;
   }

   public BlockModStairs func_149672_a(net.minecraft.world.level.block.SoundType sound) {
      return this;
   }
}
