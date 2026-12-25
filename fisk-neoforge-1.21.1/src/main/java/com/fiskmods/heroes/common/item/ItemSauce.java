package com.fiskmods.heroes.common.item;

import net.minecraft.world.food.FoodProperties;

/**
 * Port fiel de ItemSauce (1.7.10): ItemFood(5, ...) com resto de garrafa fiel (func_77642_a ->
 * remainderItem MGlassBottle... fiel: glass bottle como resto).
 */
public class ItemSauce extends net.minecraft.world.item.Item {
   public ItemSauce(int nutrition) {
      super(new net.minecraft.world.item.Item.Properties().food(new FoodProperties.Builder().nutrition(nutrition).build()));
   }
}
