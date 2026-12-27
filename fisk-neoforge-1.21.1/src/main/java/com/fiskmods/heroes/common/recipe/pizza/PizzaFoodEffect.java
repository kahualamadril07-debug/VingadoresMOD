package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaFoodEffect original integral — ajusta fome/saturação da pizza (saturação multiplica a atual)
// NOTA (1.21.1): StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaFoodEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
   public final int hunger;
   public final float saturation;

   public PizzaFoodEffect(int hunger, float saturation) {
      this.hunger = hunger;
      this.saturation = saturation;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      int a = 1 + amplified;
      nutrition.hunger = nutrition.hunger + this.hunger * a;
      nutrition.saturation = nutrition.saturation * (1.0F + this.saturation * a);
   }

   @Override
   public boolean isNegative() {
      return this.hunger < 0 || this.saturation < 0.0F;
   }

   @Override
   public String getDescription(int amplified) {
      ChatFormatting c = ChatFormatting.GRAY;
      String s = "tooltip.pizza.effects.";
      float f = this.saturation;
      if (this.hunger != 0) {
         f = this.hunger;
         s = s + "food";
      } else {
         f *= 100.0F;
         s = s + "saturation";
      }

      if (f < 0.0F) {
         c = ChatFormatting.RED;
         s = s + ".minus";
         f *= -1.0F;
      }

      return c + I18n.get(s, DECIMAL_FORMAT.format(f * (1 + amplified)));
   }
}
