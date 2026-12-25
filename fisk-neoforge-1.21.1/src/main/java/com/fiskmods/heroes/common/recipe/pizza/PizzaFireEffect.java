package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaFireEffect (1.7.10): efeito de pizza (fire) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaFireEffect implements PizzaEffect {
   public PizzaFireEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (fire) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return true;
   }
}
