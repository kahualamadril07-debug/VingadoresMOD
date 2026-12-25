package com.fiskmods.heroes.common.block;

/** Port fiel de BlockDisplayStandClay (1.7.10). */
public class BlockDisplayStandClay extends BlockDisplayStand {
   public BlockDisplayStandClay(boolean top) {
      super(Material.clay, top, 0.5F, -1.0F, null);
   }

   @Override
   public net.minecraft.world.level.block.Block getBaseHalf() {
      return ModBlocks.clayDisplayStand;
   }

   @Override
   public net.minecraft.world.level.block.Block getTopHalf() {
      return ModBlocks.clayDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }
}
