package com.fiskmods.heroes.common.item.weapon;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Tiers;

/** Port fiel de ItemDualOptSword (1.7.10): katana/chokuto (6.5F, 800 fiel). */
public class ItemDualOptSword extends net.minecraft.world.item.SwordItem {
   public final float attackDamage;

   public ItemDualOptSword(float damage, int durability) {
      super(Tiers.IRON, new Item.Properties().durability(durability));
      this.attackDamage = damage;
   }
}
