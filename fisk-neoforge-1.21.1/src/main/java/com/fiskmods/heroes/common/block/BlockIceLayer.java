package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockIceLayer (1.7.10): camada de gelo com espessura via TileEntityIceLayer.
 * BlockContainer/ITileEntityProvider -> BaseEntityBlock 1.21.1.
 */
public class BlockIceLayer extends BaseEntityBlock {
   public BlockIceLayer() {
      this(-1.0F);
   }

   public BlockIceLayer(float hardness) {
      super(Material.props(Material.packedIce, hardness, -1.0F, -1.0F, SoundType.GLASS).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityIceLayer(pos, state);
   }

   public int func_149745_a(java.util.Random rand) {
      return 0;
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockIceLayer> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockIceLayer());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}