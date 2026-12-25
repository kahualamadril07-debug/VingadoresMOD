package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockPizzaOven (1.7.10) — masonry oven. ROTATION_MATRIX preservado. */
public class BlockPizzaOven extends BaseEntityBlock {
   private static final int[] ROTATION_MATRIX = new int[]{2, 5, 3, 4};

   public BlockPizzaOven(boolean burning) {
      this(burning, -1.0F);
   }

   public BlockPizzaOven(boolean burning, float light) {
      super(Material.props(Material.rock, 3.5F, -1.0F, light, Material.SOUND_STONE));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityPizzaOven(pos, state);
   }
}
