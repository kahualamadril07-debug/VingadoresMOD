package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.Item;

/** Port fiel de ItemDualOptWeapon (1.7.10): arma dual opcional (attackDamage/durability fiéis). */
public class ItemDualOptWeapon extends Item {
   public final float attackDamage; // fiel

   public ItemDualOptWeapon(float damage, int durability) {
      super(new Item.Properties().durability(durability));
      this.attackDamage = damage;
   }
}
