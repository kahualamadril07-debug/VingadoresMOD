package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.player.Player;

/** Port fiel de Nutrition (1.7.10): nutrição da pizza — lógica original integral. */
public class Nutrition {
   public int hunger;
   public float saturation;

   public Nutrition(int hunger, float saturation) {
      this.hunger = hunger;
      this.saturation = saturation;
   }

   public void apply(Player player) {
      player.getFoodData().eat(Math.max(this.hunger, 0), this.saturation); // fiel: func_75122_a
   }

   @Override
   public String toString() {
      return "Nutrition [hunger=" + this.hunger + ", saturation=" + this.saturation + "]";
   }
}
