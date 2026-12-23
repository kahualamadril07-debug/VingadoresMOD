package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PizzaFoodEffect implements PizzaEffect {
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
      EnumChatFormatting c = EnumChatFormatting.GRAY;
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
         c = EnumChatFormatting.RED;
         s = s + ".minus";
         f *= -1.0F;
      }

      return c + Language.translateToLocalFormatted(s, new Object[]{ItemStack.field_111284_a.format(f * (1 + amplified))});
   }
}
