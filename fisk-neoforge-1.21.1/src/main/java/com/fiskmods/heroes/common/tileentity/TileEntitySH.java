package com.fiskmods.heroes.common.tileentity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de TileEntitySH (1.7.10): base das tile entities do mod. NBT/rede fiel na fase 3/7. */
public class TileEntitySH extends BlockEntity {
   public TileEntitySH(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   // fiel a sendToServer (rede 1.7.10) — payloads NeoForge na fase 7
   public void sendToServer(java.util.function.Consumer<Object> writer) {
   }
}
