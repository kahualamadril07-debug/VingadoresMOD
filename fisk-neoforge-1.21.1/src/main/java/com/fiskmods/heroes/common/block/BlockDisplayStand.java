package com.fiskmods.heroes.common.block;

import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Port fiel de BlockDisplayStand (1.7.10). BlockContainer -> BaseEntityBlock 1.21.1.
 * Sistema completo de exibicao (BlockStack/bounds/render) fiel na fase 3/4.
 */
public abstract class BlockDisplayStand extends BaseEntityBlock {
   private final boolean topHalf;
   public static Object renderingBlock; // fiel: BlockStack renderingBlock (classe BlockStack na fase 3)
   private static boolean migrating;

   public BlockDisplayStand(Material material, boolean top) {
      this(material, top, -1.0F, -1.0F, null);
   }

   public BlockDisplayStand(Material material, boolean top, float hardness, float resistance, SoundType sound) {
      super(Material.props(material, hardness, resistance, -1.0F, sound).noOcclusion());
      this.topHalf = top;
   }

   // fiel: (metadata & 8) == 8
   public static boolean isTop(int metadata) {
      return (metadata & 8) == 8;
   }

   public boolean isTopHalf() {
      return this.topHalf;
   }

   public abstract net.minecraft.world.level.block.Block getBaseHalf();

   public abstract net.minecraft.world.level.block.Block getTopHalf();

   public abstract boolean isDyable();

   @Override
   public RenderShape getRenderShape(BlockState state) {
      return RenderShape.MODEL;
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new TileEntityDisplayStand(pos, state);
   }

   // fiel: update da tile 1.7 (func_145845_h) via ticker 1.21.1
   @Override
   @SuppressWarnings("unchecked")
   public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(net.minecraft.world.level.Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
      return (lvl, pos, st, tile) -> ((com.fiskmods.heroes.common.tileentity.TileEntityDisplayStandBase)tile).tick();
   }
}
