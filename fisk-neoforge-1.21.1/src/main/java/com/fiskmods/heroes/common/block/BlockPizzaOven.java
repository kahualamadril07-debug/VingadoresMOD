package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockPizzaOven (1.7.10) — masonry oven. ROTATION_MATRIX preservado. */
public class BlockPizzaOven extends BaseEntityBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};

   public BlockPizzaOven(boolean burning) {
      this(burning, -1.0F);
   }

   public BlockPizzaOven(boolean burning, float light) {
      super(Material.props(Material.rock, 3.5F, -1.0F, light, Material.SOUND_STONE));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizzaOven(pos, state);
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockPizzaOven> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockPizzaOven(false));

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}