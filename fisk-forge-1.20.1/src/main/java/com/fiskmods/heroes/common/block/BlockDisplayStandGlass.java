package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;

public class BlockDisplayStandGlass extends BlockDisplayStand {
   public BlockDisplayStandGlass(boolean top) {
      super(Material.glass, top);
      this.setHardness(0.5F);
      this.setStepSound(Block.soundTypeGlass);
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
