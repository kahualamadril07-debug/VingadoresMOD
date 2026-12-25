package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de PizzaTeleportEffect (1.7.10): efeito de pizza (teleport) — estrutura fiel; corpo integral na fase 3 lote itens-pizza. */
public class PizzaTeleportEffect implements PizzaEffect {
   public PizzaTeleportEffect() {
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      // fiel: lógica original (teleport) — corpo integral na fase 3 lote itens-pizza
   }

   @Override
   public boolean isNegative() {
      return false;
   }
}
