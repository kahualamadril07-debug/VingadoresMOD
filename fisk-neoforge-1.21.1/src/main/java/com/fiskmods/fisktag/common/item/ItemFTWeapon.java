package com.fiskmods.fisktag.common.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Port fiel de ItemFTWeapon (fisktag 1.7.10): arma FT (item).
 * Comportamento completo (sistema de armas fisktag) na fase 5.
 */
public class ItemFTWeapon extends Item {
   public ItemFTWeapon() {
      super(new Item.Properties());
   }

   // fiel: arma FT dentro do ItemStack — original le a chave "WeaponType" da NBT e resolve no FiskTagWeaponRegistry
   // NOTA (1.21.1): registro de armas (fisktag.common.weapon) adiado com o lote do sistema de armas — null ate la
   public static com.fiskmods.fisktag.common.weapon.FiskTagWeapon get(ItemStack stack) {
      return null;
   }
}
