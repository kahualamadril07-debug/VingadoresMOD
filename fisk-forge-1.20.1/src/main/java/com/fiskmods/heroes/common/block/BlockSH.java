package com.fiskmods.heroes.common.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Material;

public class BlockSH extends Block {
   public BlockSH(Material material) {
      super(material);
   }

   public BlockSH setHarvestLvl(String toolClass, int level) {
      this.setHarvestLevel(toolClass, level);
      return this;
   }
}
