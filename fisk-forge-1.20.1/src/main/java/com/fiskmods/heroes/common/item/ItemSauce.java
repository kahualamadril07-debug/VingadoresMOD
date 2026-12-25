package com.fiskmods.heroes.common.item;

import net.minecraft.world.item.UseAnim;
import com.fiskmods.heroes.common.compat.item.ItemSoup;
import net.minecraft.world.item.ItemStack;

public class ItemSauce extends ItemSoup {
   public ItemSauce(int foodLevel) {
      super(foodLevel);
   }

   public UseAnim getItemUseAction(ItemStack stack) {
      return UseAnim.drink;
   }
}
