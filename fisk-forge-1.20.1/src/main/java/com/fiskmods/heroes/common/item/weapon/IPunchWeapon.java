package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;

public interface IPunchWeapon {
   default boolean isPunchWeapon(ItemStack stack) {
      return true;
   }
}
