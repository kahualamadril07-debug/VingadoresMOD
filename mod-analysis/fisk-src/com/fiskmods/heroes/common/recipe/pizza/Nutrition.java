package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.player.EntityPlayer;

public class Nutrition {
   public int hunger;
   public float saturation;

   public Nutrition(int hunger, float saturation) {
      this.hunger = hunger;
      this.saturation = saturation;
   }

   public void apply(EntityPlayer player) {
      player.func_71024_bL().func_75122_a(Math.max(this.hunger, 0), this.saturation);
   }

   @Override
   public String toString() {
      return "Nutrition [hunger=" + this.hunger + ", saturation=" + this.saturation + "]";
   }
}
