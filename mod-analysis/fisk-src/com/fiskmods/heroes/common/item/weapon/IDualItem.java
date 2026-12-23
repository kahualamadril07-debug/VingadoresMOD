package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IDualItem {
   default boolean isDual(ItemStack stack) {
      return true;
   }

   default boolean canSwingOffHand(EntityPlayer player, ItemStack stack) {
      return true;
   }

   boolean onEntitySwingOffHand(EntityPlayer var1, ItemStack var2);

   boolean onSwingEnd(EntityPlayer var1, ItemStack var2, boolean var3);

   static boolean test(ItemStack stack) {
      return stack != null && stack.func_77973_b() instanceof IDualItem && ((IDualItem)stack.func_77973_b()).isDual(stack);
   }
}
