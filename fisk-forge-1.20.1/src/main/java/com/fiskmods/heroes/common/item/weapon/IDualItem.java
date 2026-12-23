package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public interface IDualItem {
   default boolean isDual(ItemStack stack) {
      return true;
   }

   default boolean canSwingOffHand(Player player, ItemStack stack) {
      return true;
   }

   boolean onEntitySwingOffHand(Player var1, ItemStack var2);

   boolean onSwingEnd(Player var1, ItemStack var2, boolean var3);

   static boolean test(ItemStack stack) {
      return stack != null && stack.getItem() instanceof IDualItem && ((IDualItem)stack.getItem()).isDual(stack);
   }
}
