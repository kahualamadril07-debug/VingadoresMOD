package com.fiskmods.heroes.common.item;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemMoonshroom extends BlockItem {
   public ItemMoonshroom(Block block) {
      super(block);
   }

   public String getPotionEffect(ItemStack stack) {
      return "!1 &0+0 &1+1 &2+2 &3-3";
   }
}
