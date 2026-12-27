package com.fiskmods.heroes.common.recipe.pizza;

import java.text.DecimalFormat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaDamageEffect original integral — dano direto na entidade
// NOTA (1.21.1): DamageSource estática 1.7 -> ResourceKey<DamageType> resolvido no execute (único uso: DamageTypes.GENERIC); StatCollector -> I18n; ItemStack.field_111284_a -> DecimalFormat("#,##0.0").
public class PizzaDamageEffect implements PizzaEffect {
   private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#,##0.0");
   public final ResourceKey<DamageType> source;
   public final float damage;

   public PizzaDamageEffect(ResourceKey<DamageType> source, float damage) {
      this.source = source;
      this.damage = damage;
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      DamageSource damage = new DamageSource(entity.level().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(this.source));
      entity.hurt(damage, this.damage * (1 + amplified));
   }

   @Override
   public boolean isNegative() {
      return true;
   }

   @Override
   public String getDescription(int amplified) {
      return ChatFormatting.RED + I18n.get("tooltip.pizza.effects.damage", DECIMAL_FORMAT.format(this.damage * (1 + amplified)));
   }
}
