package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaExplosionEffect (1.7.10): efeito de pizza (explosion) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaExplosionEffect implements PizzaEffect {
   public PizzaExplosionEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (explosion) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return true;
   }
}
