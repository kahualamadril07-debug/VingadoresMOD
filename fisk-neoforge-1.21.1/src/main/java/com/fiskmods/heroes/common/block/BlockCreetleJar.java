package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockCreetleJar (1.7.10). Vidro fiel; logica do creetle na fase 3. */
public class BlockCreetleJar extends BaseEntityBlock {
   public BlockCreetleJar() {
      super(Material.props(Material.cloth, -1.0F, -1.0F, -1.0F, net.minecraft.world.level.block.SoundType.GLASS).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityCreetleJar(pos, state);
   }


   // fiel: codec obrigatorio do 1.21.1 (nao existia no 1.7.10 — construcao fiel do bloco)
   private static final com.mojang.serialization.MapCodec<BlockCreetleJar> CODEC = net.minecraft.world.level.block.Block.simpleCodec(props -> new BlockCreetleJar());

   @Override
   public com.mojang.serialization.MapCodec<? extends net.minecraft.world.level.block.BaseEntityBlock> codec() {
      return CODEC;
   }
}