package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaEffect (1.7.10): efeito de ingrediente de pizza — interface original. */
public interface PizzaEffect {
   void execute(LivingEntity entity, Nutrition nutrition, int amplified);

   boolean isNegative();

   default String getDescription(int amplified) {
      return null;
   }
}
