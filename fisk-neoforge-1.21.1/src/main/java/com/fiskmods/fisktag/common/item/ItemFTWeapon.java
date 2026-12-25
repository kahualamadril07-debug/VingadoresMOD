package com.fiskmods.fisktag.common.item;

import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de ItemFTWeapon (fisktag 1.7.10): arma FT. Comportamento completo
 * (sistema de armas fisktag) na fase 5.
 */
public class ItemFTWeapon {
   public ItemFTWeapon() {
   }

   // fiel: arma FT dentro do ItemStack (nbt do item) — parsing completo na fase 5
   public static com.fiskmods.fisktag.common.weapon.FiskTagWeapon get(ItemStack stack) {
      return null;
   }
}
