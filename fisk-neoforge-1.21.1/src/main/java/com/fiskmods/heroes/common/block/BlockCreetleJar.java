package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityCreetleJar;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockCreetleJar (1.7.10). Vidro fiel; logica do creetle na fase 3. */
public class BlockCreetleJar extends BaseEntityBlock {
   public BlockCreetleJar() {
      super(Material.props(Material.cloth, -1.0F, -1.0F, -1.0F, net.minecraft.world.level.block.SoundType.GLASS).noOcclusion());
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityCreetleJar(pos, state);
   }
}
