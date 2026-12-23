package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.level.entity.LivingEntity;

public interface PizzaEffect {
   void execute(LivingEntity var1, Nutrition var2, int var3);

   boolean isNegative();

   default String getDescription(int amplified) {
      return null;
   }
}
