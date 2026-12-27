// Port fiel de IPunchWeapon (1.7.10): marca o item como arma de soco (animação de punch).
package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.ItemStack;

public interface IPunchWeapon {
   default boolean isPunchWeapon(ItemStack stack) {
      return true;
   }
}
