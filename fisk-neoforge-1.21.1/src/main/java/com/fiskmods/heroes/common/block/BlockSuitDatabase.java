package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

// fiel: BlockSuitDatabase original (1.7.10) — bloco da tela do banco de trajes com a tile
// TileEntitySuitDatabase tickando nos dois lados (molde BlockPizzaBox F6bv).
// NOTA (1.21.1): func_149727_a (onBlockActivated) abre as GUIs 9/10 — containers/GUI adiadas
// (F7); o sync/rede da tile (MessageTileTrigger) tambem F7. Codec obrigatorio na 1.21.1.
public class BlockSuitDatabase extends BaseEntityBlock {
   public BlockSuitDatabase() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitDatabase(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntitySuitDatabase(pos, state);
   }

   // fiel: o update da tile 1.7 (func_145845_h) via ticker do bloco
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((TileEntitySuitDatabase)tile).tick();
   }

   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockSuitDatabase> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockSuitDatabase());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}
