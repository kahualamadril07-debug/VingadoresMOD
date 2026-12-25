package com.fiskmods.heroes.common.item;

import net.minecraft.world.food.FoodProperties;

/**
 * Port fiel de ItemCreetleChip (1.7.10): ItemFood(1, 20.0F, false) fiel ->
 * comida 1 nutrição, saturacao 20.0 (preservadas). Efeito de StatusEffect na fase 3.
 */
public class ItemCreetleChip extends net.minecraft.world.item.Item {
   public ItemCreetleChip() {
      super(new net.minecraft.world.item.Item.Properties().food(new FoodProperties.Builder().nutrition(1).saturationModifier(20.0F).build()));
   }

   // fiel a func_77626_a (maxItemUseDuration = 10 — tempo de comida rapido)
   public int func_77626_a(net.minecraft.world.item.ItemStack stack) {
      return 10;
   }
}
