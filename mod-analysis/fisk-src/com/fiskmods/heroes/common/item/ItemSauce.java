package com.fiskmods.heroes.common.item;

import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemSoup;
import net.minecraft.item.ItemStack;

public class ItemSauce extends ItemSoup {
   public ItemSauce(int foodLevel) {
      super(foodLevel);
   }

   public EnumAction func_77661_b(ItemStack stack) {
      return EnumAction.drink;
   }
}
