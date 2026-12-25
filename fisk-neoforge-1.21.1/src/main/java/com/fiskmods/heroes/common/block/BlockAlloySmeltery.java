package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityAlloySmeltery;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Port fiel de BlockAlloySmeltery (1.7.10). BlockContainer -> BaseEntityBlock. Fornalha fiel na fase 3. */
public class BlockAlloySmeltery extends BaseEntityBlock {
   private final boolean isBurning;
   private static boolean updatingState;

   public BlockAlloySmeltery(boolean burning) {
      this(burning, -1.0F);
   }

   public BlockAlloySmeltery(boolean burning, float light) {
      super(Material.props(Material.rock, 5.0F, 10.0F, light, Material.SOUND_STONE));
      this.isBurning = burning;
   }

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityAlloySmeltery(pos, state);
   }
}
