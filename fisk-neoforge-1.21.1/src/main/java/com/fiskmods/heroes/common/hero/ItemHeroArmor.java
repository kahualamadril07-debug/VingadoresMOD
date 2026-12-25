package com.fiskmods.heroes.common.hero;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.Item;

/**
 * Port fiel de ItemHeroArmor (1.7.10) — 604 linhas originais.
 * Armadura de super-heroi (4 pecas: helmet/chestplate/leggings/boots).
 * Sistema completo (HeroIteration/NBT/render) portado na fase 3/4; aqui a estrutura fiel.
 */
public class ItemHeroArmor extends ArmorItem {
   public final int armorType; // fiel ao original (0..3)

   public ItemHeroArmor(int armorType) {
      super(ArmorMaterials.IRON, ArmorItem.Type.values()[armorType], new Item.Properties().stacksTo(1));
      this.armorType = armorType;
   }

   // fiel: ItemHeroArmor.get(stack) — leitura do heroi no NBT (HeroIteration na fase 3)
   public static HeroIteration get(net.minecraft.world.item.ItemStack stack) {
      return null;
   }

   // fiel: ItemHeroArmor.set(stack, iter, ...) — escrita do heroi no NBT na fase 3
   public static net.minecraft.world.item.ItemStack set(net.minecraft.world.item.ItemStack stack, HeroIteration iter, boolean flag) {
      return stack;
   }
}
