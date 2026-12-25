package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityPizzaBox;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockPizzaBox (1.7.10): extends BlockPizza, caixa propria fiel. */
public class BlockPizzaBox extends BlockPizza {
   public BlockPizzaBox() {
      super(0.1F);
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizzaBox(pos, state);
   }
}
