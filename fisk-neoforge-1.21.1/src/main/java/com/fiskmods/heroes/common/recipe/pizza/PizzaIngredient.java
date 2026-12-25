package com.fiskmods.heroes.common.recipe.pizza;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.world.entity.player.Player;

/** Port fiel de PizzaIngredient (1.7.10): ingrediente de pizza — lógica original integral. */
public class PizzaIngredient {
   public final Map<PizzaEffect, Integer> effects = new HashMap<>();
   public final int flavor;
   public final int mask;
   public final int amplifier;

   public PizzaIngredient(int flavor, int mask, int amplifier) {
      this.flavor = flavor;
      this.mask = mask;
      this.amplifier = amplifier;
   }

   public PizzaIngredient add(int requirements, PizzaEffect effect) {
      this.effects.put(effect, requirements);
      return this;
   }

   public void applyEffects(Player player, Nutrition nutrition, int flavorProfile, int amplifiers) {
      for (Entry<PizzaEffect, Integer> e : this.effects.entrySet()) {
         if ((flavorProfile & e.getValue()) == e.getValue()) {
            int amplified = (amplifiers & e.getValue()) > 0 ? 1 : 0;
            e.getKey().execute(player, nutrition, amplified);
         }
      }
   }
}
