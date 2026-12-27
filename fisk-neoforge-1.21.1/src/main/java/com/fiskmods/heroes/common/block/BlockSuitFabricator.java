package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitFabricator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockSuitFabricator (1.7.10). DIRECTIONS preservado; GUI/receitas na fase 3. */
public class BlockSuitFabricator extends BaseEntityBlock {
   // fiel: (metadata & 4) != 0
   public static boolean isVertical(int metadata) {
      return (metadata & 4) != 0;
   }

   // fiel: (metadata & 8) != 0
   public static boolean isFront(int metadata) {
      return (metadata & 8) != 0;
   }

   public static final int[][] DIRECTIONS = new int[][]{{0, 1}, {-1, 0}, {0, -1}, {1, 0}};

   public BlockSuitFabricator() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitFabricator(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntitySuitFabricator(pos, state);
   }


   // fiel: update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntitySuitFabricator)tile).tick();
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockSuitFabricator> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockSuitFabricator());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}