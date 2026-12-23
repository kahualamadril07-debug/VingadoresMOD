package com.fiskmods.heroes.common.item;

import net.minecraft.block.Block;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

public class ItemMoonshroom extends ItemBlock {
   public ItemMoonshroom(Block block) {
      super(block);
   }

   public String func_150896_i(ItemStack stack) {
      return "!1 &0+0 &1+1 &2+2 &3-3";
   }
}
