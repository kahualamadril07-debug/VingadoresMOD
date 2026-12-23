package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

public interface IDualOptionalItem extends IDualItem {
   String TAG_DUAL = "Dual";

   @Override
   default boolean isDual(ItemStack stack) {
      return stack.hasTag() && stack.getTag().getBoolean("Dual");
   }

   static ItemStack setDual(ItemStack stack) {
      if (!stack.hasTag()) {
         stack.setTag(new CompoundTag());
      }

      stack.getTag().putBoolean("Dual", true);
      return stack;
   }

   static boolean getIsDual(ItemStack stack) {
      return stack.getItem() instanceof IDualOptionalItem && ((IDualOptionalItem)stack.getItem()).isDual(stack);
   }
}
