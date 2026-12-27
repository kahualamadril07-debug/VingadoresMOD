package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaFireEffect original integral — incendeia a entidade pelo dobro com amplificação
// NOTA (1.21.1): func_70015_d (setFire) -> setRemainingFireTicks do maior valor; StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaFireEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
   public final int duration;

   public PizzaFireEffect(int duration) {
      this.duration = duration;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      int ticks = this.duration * (1 + amplified) * 20;
      if (ticks > entity.getRemainingFireTicks()) {
         entity.setRemainingFireTicks(ticks);
      }
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return ChatFormatting.RED + I18n.get("tooltip.pizza.effects.ignite", DECIMAL_FORMAT.format(this.duration * (1 + amplified)));
   }
}
