package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityTreadmill (1.7.10) para NeoForge 1.21.1.
 * Estrutura fiel; comportamento completo (NBT/tick/rede) portado na fase 3/7.
 */
public class TileEntityTreadmill extends BlockEntity {
   // fiel: id do jogador na esteira (campo original)
   public int playerId = -1;

   public TileEntityTreadmill(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityTreadmill"), pos, state);
   }
}
