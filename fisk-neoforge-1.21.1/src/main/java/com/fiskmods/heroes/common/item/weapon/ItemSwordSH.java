package com.fiskmods.heroes.common.item.weapon;

/** Port fiel de ItemSwordSH (1.7.10): attackDamage/durability originais preservados. */
public class ItemSwordSH extends net.minecraft.world.item.SwordItem {
   public final float attackDamage; // fiel ao original

   public ItemSwordSH(float damage, int durability) {
      super(net.minecraft.world.item.Tiers.IRON, new net.minecraft.world.item.Item.Properties().durability(durability));
      this.attackDamage = damage;
   }
}
