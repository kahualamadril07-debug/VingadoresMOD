package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PizzaHealEffect implements PizzaEffect {
   public final float amount;

   public PizzaHealEffect(float amount) {
      this.amount = amount;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      entity.heal(this.amount * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return false;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.GREEN
         + Language.translateToLocalFormatted("tooltip.pizza.effects.heal", new Object[]{ItemStack.field_111284_a.format(this.amount * (1 + amplified))});
   }
}
