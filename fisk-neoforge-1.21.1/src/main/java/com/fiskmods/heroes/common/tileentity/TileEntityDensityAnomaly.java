package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityDensityAnomaly (1.7.10) para NeoForge 1.21.1.
 * Estrutura fiel; comportamento completo (NBT/tick/rede) portado na fase 3/7.
 */
public class TileEntityDensityAnomaly extends BlockEntity {
   public TileEntityDensityAnomaly(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityDensityAnomaly"), pos, state);
   }
}
