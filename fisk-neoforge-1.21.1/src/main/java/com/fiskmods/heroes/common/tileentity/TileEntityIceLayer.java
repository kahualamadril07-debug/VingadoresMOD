package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityIceLayer (1.7.10): campo thickness preservado. */
public class TileEntityIceLayer extends BlockEntity {
   public int thickness; // fiel ao original (espessura da camada de gelo)

   public TileEntityIceLayer(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityIceLayer"), pos, state);
   }
}
