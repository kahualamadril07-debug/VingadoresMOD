package com.fiskmods.heroes.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

public class BlockSH extends Block {
   public BlockSH(Material material) {
      super(material);
   }

   public BlockSH setHarvestLvl(String toolClass, int level) {
      this.setHarvestLevel(toolClass, level);
      return this;
   }
}
