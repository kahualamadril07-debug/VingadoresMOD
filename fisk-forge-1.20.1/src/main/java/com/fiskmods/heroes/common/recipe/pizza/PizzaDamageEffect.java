package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PizzaDamageEffect implements PizzaEffect {
   public final DamageSource source;
   public final float damage;

   public PizzaDamageEffect(DamageSource source, float damage) {
      this.source = source;
      this.damage = damage;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      entity.attackEntityFrom(this.source, this.damage * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.RED
         + Language.translateToLocalFormatted("tooltip.pizza.effects.damage", new Object[]{ItemStack.field_111284_a.format(this.damage * (1 + amplified))});
   }
}
