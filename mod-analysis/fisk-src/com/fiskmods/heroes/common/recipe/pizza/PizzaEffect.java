package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.EntityLivingBase;

public interface PizzaEffect {
   void execute(EntityLivingBase var1, Nutrition var2, int var3);

   boolean isNegative();

   default String getDescription(int amplified) {
      return null;
   }
}
