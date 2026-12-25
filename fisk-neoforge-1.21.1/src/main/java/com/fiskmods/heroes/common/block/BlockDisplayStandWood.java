package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.SoundType;

/** Port fiel de BlockDisplayStandWood (1.7.10). */
public class BlockDisplayStandWood extends BlockDisplayStand {
   public BlockDisplayStandWood(boolean top) {
      super(Material.wood, top, 0.5F, -1.0F, SoundType.WOOD);
   }

   @Override
   public net.minecraft.world.level.block.Block getBaseHalf() {
      return ModBlocks.woodDisplayStand;
   }

   @Override
   public net.minecraft.world.level.block.Block getTopHalf() {
      return ModBlocks.woodDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }
}
