package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PizzaFireEffect implements PizzaEffect {
   public final int duration;

   public PizzaFireEffect(int duration) {
      this.duration = duration;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      entity.setFire(this.duration * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.RED
         + Language.translateToLocalFormatted("tooltip.pizza.effects.ignite", new Object[]{ItemStack.field_111284_a.format(this.duration * (1 + amplified))});
   }
}
