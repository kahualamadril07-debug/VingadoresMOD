package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Port fiel de IDualOptionalItem (1.7.10). TAG_DUAL "Dual" preservado.
 * NBT 1.7.10 -> DataComponents.CUSTOM_DATA 1.21.1 (mesma chave "Dual", mesmo comportamento).
 */
public interface IDualOptionalItem extends IDualItem {
   String TAG_DUAL = "Dual";

   @Override
   default boolean isDual(ItemStack stack) {
      CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
      return data.copyTag().getBoolean("Dual");
   }

   static ItemStack setDual(ItemStack stack) {
      CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
      tag.putBoolean("Dual", true);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      return stack;
   }

   static boolean getIsDual(ItemStack stack) {
      return stack.getItem() instanceof IDualOptionalItem && ((IDualOptionalItem)stack.getItem()).isDual(stack);
   }
}
