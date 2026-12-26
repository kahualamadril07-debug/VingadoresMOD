package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntityPizzaBox (1.7.10): campos do renderer fiéis; comportamento na fase entity. */
public class TileEntityPizzaBox extends BlockEntity {
   public int rotation;
   public float lidOpenTimer;
   public float prevLidOpenTimer;

   public TileEntityPizzaBox(BlockPos pos, BlockState state) {
      super(com.fiskmods.heroes.common.registry.RegistryBuilder.getTileType("TileEntityPizzaBox"), pos, state);
   }
}
