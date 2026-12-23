package com.fiskmods.heroes.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockDisplayStandGlass extends BlockDisplayStand {
   public BlockDisplayStandGlass(boolean top) {
      super(Material.field_151592_s, top);
      this.func_149711_c(0.5F);
      this.func_149672_a(Block.field_149778_k);
   }

   @Override
   public Block getBaseHalf() {
      return ModBlocks.glassDisplayStand;
   }

   @Override
   public Block getTopHalf() {
      return ModBlocks.glassDisplayStandTop;
   }

   @Override
   public boolean isDyable() {
      return false;
   }
}
