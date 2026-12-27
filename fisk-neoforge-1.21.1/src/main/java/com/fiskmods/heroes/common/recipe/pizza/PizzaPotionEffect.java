package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaPotionEffect original integral — aplica/amplia a poção somando a duração restante
// NOTA (1.21.1): Potion -> Holder<MobEffect>; StatCollector -> I18n; StringUtils.func_76337_a replicado localmente; func_76393_a (getName) -> getDescriptionId.
public class PizzaPotionEffect implements PizzaEffect {
   public final Holder<MobEffect> potion;
   public final int duration;
   public final int amplifier;

   public PizzaPotionEffect(Holder<MobEffect> potion, int duration, int amplifier) {
      this.potion = potion;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public PizzaPotionEffect(Holder<MobEffect> potion, int duration) {
      this(potion, duration, 0);
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      MobEffectInstance effect = entity.getEffect(this.potion);
      int t = this.duration * (1 + amplified);
      if (effect != null) {
         t += effect.getDuration();
      }

      entity.addEffect(new MobEffectInstance(this.potion, t, this.amplifier));
   }

   @Override
   public boolean isNegative() {
      return !this.potion.value().isBeneficial();
   }

   @Override
   public String getDescription(int amplified) {
      String s = I18n.get(this.potion.value().getDescriptionId()).trim();
      int i = this.duration * (1 + amplified);
      if (this.amplifier > 0) {
         s = s + " " + I18n.get("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + ticksToElapsedTime(i) + ")";
      }

      return (this.potion.value().isBeneficial() ? ChatFormatting.GRAY : ChatFormatting.RED) + s;
   }

   // fiel: StringUtils.func_76337_a (ticksToElapsedTime) original — "5s" / "2m 5s"
   private static String ticksToElapsedTime(int ticks) {
      int i = ticks / 20;
      int j = i / 60;
      i %= 60;
      return j > 0 ? j + "m " + i + "s" : i + "s";
   }
}
