package com.fiskmods.heroes.common.enchantment;

import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnumEnchantmentType;
import net.minecraft.item.ItemStack;

public class EnchantmentBottomless extends Enchantment {
   public EnchantmentBottomless(int id, int weight) {
      super(id, weight, EnumEnchantmentType.weapon);
      this.func_77322_b("fiskheroes.infinity");
   }

   public int func_77321_a(int level) {
      return 7 * level;
   }

   public int func_77317_b(int level) {
      return super.func_77321_a(level) + 50;
   }

   public int func_77325_b() {
      return 5;
   }

   public boolean func_92089_a(ItemStack stack) {
      return stack.func_77973_b() == ModItems.quiver;
   }

   public boolean func_77326_a(Enchantment enchantment) {
      return super.func_77326_a(enchantment) && enchantment.field_77352_x != SHEnchantments.capacity.field_77352_x;
   }
}
