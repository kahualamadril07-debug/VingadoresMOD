package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;

public class PizzaExplosionEffect implements PizzaEffect {
   public final float size;

   public PizzaExplosionEffect(float size) {
      this.size = size;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      entity.worldObj
         .createExplosion(
            null, entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, 1.0F + this.size * (1 + amplified), false
         );
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return EnumChatFormatting.RED
         + Language.translateToLocalFormatted("tooltip.pizza.effects.explode", new Object[]{ItemStack.field_111284_a.format(this.size * (1 + amplified))});
   }
}
