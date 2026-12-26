package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockDisplayHologram (1.7.10) — holographic_display_stand. */
public class BlockDisplayHologram extends BaseEntityBlock {
   public BlockDisplayHologram() {
      super(Material.props(Material.iron, -1.0F, -1.0F, -1.0F, Material.SOUND_METAL).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDisplayHologram(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker 1.21.1
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntityDisplayHologram)tile).tick();
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockDisplayHologram> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockDisplayHologram());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}