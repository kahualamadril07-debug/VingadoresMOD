package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaHealEffect (1.7.10): efeito de pizza (heal) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaHealEffect implements PizzaEffect {
   public PizzaHealEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (heal) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return false;
   }
}
