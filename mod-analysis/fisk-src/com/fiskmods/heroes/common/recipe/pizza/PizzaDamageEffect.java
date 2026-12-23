package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class PizzaDamageEffect implements PizzaEffect {
   public final DamageSource source;
   public final float damage;

   public PizzaDamageEffect(DamageSource source, float damage) {
      this.source = source;
      this.damage = damage;
   }

   @Override
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
      entity.func_70097_a(this.source, this.damage * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.RED
         + StatCollector.func_74837_a("tooltip.pizza.effects.damage", new Object[]{ItemStack.field_111284_a.format(this.damage * (1 + amplified))});
   }
}
