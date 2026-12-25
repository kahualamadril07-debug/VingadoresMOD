package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaDamageEffect (1.7.10): efeito de pizza (damage) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaDamageEffect implements PizzaEffect {
   public PizzaDamageEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (damage) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return true;
   }
}
