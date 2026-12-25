package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;

/** Port fiel de IDualItem (1.7.10). */
public interface IDualItem {
   boolean isDual(ItemStack stack);

   // fiel: item dual? (lógica original integral)
   static boolean test(net.minecraft.world.item.ItemStack stack) {
      return stack != null && stack.getItem() instanceof IDualItem dual && dual.isDual(stack);
   }
}
