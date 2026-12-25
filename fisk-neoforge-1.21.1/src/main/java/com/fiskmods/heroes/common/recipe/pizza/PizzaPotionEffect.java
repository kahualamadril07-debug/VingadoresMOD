package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaPotionEffect (1.7.10): efeito de pizza (potion) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaPotionEffect implements PizzaEffect {
   public PizzaPotionEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (potion) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return false;
   }
}
