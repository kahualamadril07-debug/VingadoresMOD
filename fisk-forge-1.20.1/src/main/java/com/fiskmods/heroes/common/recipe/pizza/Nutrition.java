package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.level.entity.player.Player;

public class Nutrition {
   public int hunger;
   public float saturation;

   public Nutrition(int hunger, float saturation) {
      this.hunger = hunger;
      this.saturation = saturation;
   }

   public void apply(Player player) {
      player.getFoodStats().addStats(Math.max(this.hunger, 0), this.saturation);
   }

   @Override
   public String toString() {
      return "Nutrition [hunger=" + this.hunger + ", saturation=" + this.saturation + "]";
   }
}
