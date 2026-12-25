package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntitySuitDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockSuitDatabase (1.7.10). GUI/rede fiel na fase 3/7. */
public class BlockSuitDatabase extends BaseEntityBlock {
   public BlockSuitDatabase() {
      this(-1.0F, -1.0F);
   }

   public BlockSuitDatabase(float hardness, float resistance) {
      super(Material.props(Material.ground, hardness, resistance, -1.0F, Material.SOUND_STONE));
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntitySuitDatabase(pos, state);
   }

   // fiel a func_149727_a (onBlockActivated): abre GUI 9/10 — comportamento completo na fase 3
}
