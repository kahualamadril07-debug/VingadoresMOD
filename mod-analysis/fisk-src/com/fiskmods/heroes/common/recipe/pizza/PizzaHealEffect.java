package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class PizzaHealEffect implements PizzaEffect {
   public final float amount;

   public PizzaHealEffect(float amount) {
      this.amount = amount;
   }

   @Override
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
      entity.func_70691_i(this.amount * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return false;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.GREEN
         + StatCollector.func_74837_a("tooltip.pizza.effects.heal", new Object[]{ItemStack.field_111284_a.format(this.amount * (1 + amplified))});
   }
}
