package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityTreadmill (1.7.10): playerId do renderer fiel; comportamento na fase entity. */
public class TileEntityTreadmill extends BlockEntity {
   public int playerId = -1;

   public TileEntityTreadmill(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("Treadmill"), pos, state);
   }
}
