package com.fiskmods.heroes.common.block;

/** Port fiel de BlockTreadmill (1.7.10). DIRECTIONS preservado; logica na fase 3. */
public class BlockTreadmill extends net.minecraft.world.level.block.HorizontalDirectionalBlock {
   public static final int[][] directions = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockTreadmill() {
      this(-1.0F);
   }

   public BlockTreadmill(float hardness) {
      super(Material.props(Material.ground, hardness, -1.0F, -1.0F, Material.SOUND_STONE).noOcclusion());
   }

   // fiel: facing horizontal (BlockDirectional 1.7.10 -> HorizontalDirectionalBlock 1.21.1)
   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> builder) {
      builder.add(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockTreadmill> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockTreadmill());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.HorizontalDirectionalBlock> codec() {
      return CODEC;
   }
}