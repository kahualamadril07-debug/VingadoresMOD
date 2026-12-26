package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntitySuitDatabase (1.7.10): campos do renderer fiéis; comportamento na fase entity. */
public class TileEntitySuitDatabase extends BlockEntity {
   public int playersUsing;
   public float openTimer;
   public float prevOpenTimer;

   public TileEntitySuitDatabase(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntitySuitDatabase"), pos, state);
   }
}
