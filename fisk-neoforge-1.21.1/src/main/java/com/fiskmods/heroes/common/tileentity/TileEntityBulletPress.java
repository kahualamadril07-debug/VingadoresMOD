package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de TileEntityBulletPress (1.7.10) para NeoForge 1.21.1.
 * Campos do renderer fiéis; comportamento completo (NBT/tick/rede) na fase entity.
 */
public class TileEntityBulletPress extends BlockEntity {
   public float pressAmount;
   public float prevPressAmount;

   public TileEntityBulletPress(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityBulletPress"), pos, state);
   }
}
