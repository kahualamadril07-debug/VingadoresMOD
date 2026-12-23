package com.fiskmods.heroes.common.enchantment;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnumEnchantmentType;
import net.minecraft.world.item.ItemStack;

public class EnchantmentHolding extends Enchantment {
   public EnchantmentHolding(int id, int weight) {
      super(id, weight, EnchantmentCategory.weapon);
      this.setName("fiskheroes.capacity");
   }

   public int getMinEnchantability(int level) {
      return 15 + (level - 1) * 9;
   }

   public int getMaxEnchantability(int level) {
      return super.getMinEnchantability(level) + 50;
   }

   public int getMaxLevel() {
      return 3;
   }

   public boolean canApply(ItemStack stack) {
      return stack.getItem() == ModItems.quiver;
   }

   public boolean canApplyTogether(Enchantment enchantment) {
      return super.canApplyTogether(enchantment) && enchantment.effectId != SHEnchantments.infinity.effectId;
   }
}
