package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaFoodEffect (1.7.10): efeito de pizza (food) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaFoodEffect implements PizzaEffect {
   public PizzaFoodEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (food) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return false;
   }
}
