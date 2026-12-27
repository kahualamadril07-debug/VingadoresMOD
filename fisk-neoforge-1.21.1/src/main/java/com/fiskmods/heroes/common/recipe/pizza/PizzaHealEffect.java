package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaHealEffect original integral — cura amount*(1+amplified)
// NOTA (1.21.1): StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaHealEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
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
      return ChatFormatting.GREEN + I18n.get("tooltip.pizza.effects.heal", DECIMAL_FORMAT.format(this.amount * (1 + amplified)));
   }
}
