package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityBulletPress;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockBulletPress (1.7.10). BlockDirectional -> HorizontalDirectionalBlock 1.21.1. */
public class BlockBulletPress extends HorizontalDirectionalBlock {
   public BlockBulletPress() {
      super(Material.props(Material.ground, 10.0F, 100.0F, -1.0F, Material.SOUND_STONE).noOcclusion());
   }

   // fiel: facing horizontal (BlockDirectional 1.7.10 -> HorizontalDirectionalBlock 1.21.1)
   @Override
   protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.state.BlockState> builder) {
      builder.add(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
   }
}