package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IDualOptionalItem extends IDualItem {
   String TAG_DUAL = "Dual";

   @Override
   default boolean isDual(ItemStack stack) {
      return stack.func_77942_o() && stack.func_77978_p().func_74767_n("Dual");
   }

   static ItemStack setDual(ItemStack stack) {
      if (!stack.func_77942_o()) {
         stack.func_77982_d(new NBTTagCompound());
      }

      stack.func_77978_p().func_74757_a("Dual", true);
      return stack;
   }

   static boolean getIsDual(ItemStack stack) {
      return stack.func_77973_b() instanceof IDualOptionalItem && ((IDualOptionalItem)stack.func_77973_b()).isDual(stack);
   }
}
