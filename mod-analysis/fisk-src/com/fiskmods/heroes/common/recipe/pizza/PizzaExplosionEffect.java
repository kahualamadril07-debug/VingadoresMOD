package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;

public class PizzaExplosionEffect implements PizzaEffect {
   public final float size;

   public PizzaExplosionEffect(float size) {
      this.size = size;
   }

   @Override
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
      entity.field_70170_p
         .func_72876_a(
            null, entity.field_70165_t, entity.field_70163_u + entity.func_70047_e(), entity.field_70161_v, 1.0F + this.size * (1 + amplified), false
         );
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.RED
         + StatCollector.func_74837_a("tooltip.pizza.effects.explode", new Object[]{ItemStack.field_111284_a.format(this.size * (1 + amplified))});
   }
}
