package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

// fiel: PizzaExplosionEffect original integral — explosão de raio 1+size*(1+amplified) nos olhos da entidade
// NOTA (1.21.1): func_72876_a (createExplosion, isSmoking=false) -> explode(..., false, BLOCK); StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaExplosionEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
   public final float size;

   public PizzaExplosionEffect(float size) {
      this.size = size;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      entity.level()
         .explode(null, entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ(), 1.0F + this.size * (1 + amplified), false, Level.ExplosionInteraction.BLOCK);
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return ChatFormatting.RED + I18n.get("tooltip.pizza.effects.explode", DECIMAL_FORMAT.format(this.size * (1 + amplified)));
   }
}
