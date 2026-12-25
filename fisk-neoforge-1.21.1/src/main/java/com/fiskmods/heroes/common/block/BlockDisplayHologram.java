package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayHologram;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockDisplayHologram (1.7.10) — holographic_display_stand. */
public class BlockDisplayHologram extends BaseEntityBlock {
   public BlockDisplayHologram() {
      super(Material.props(Material.iron, -1.0F, -1.0F, -1.0F, Material.SOUND_METAL).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDisplayHologram(pos, state);
   }
}
