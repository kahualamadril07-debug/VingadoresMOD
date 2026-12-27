package com.fiskmods.heroes.common.recipe.pizza;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.LivingEntity;

// fiel: PizzaStatEffect original integral — aplica/amplia o StatEffect somando a duração restante
// NOTA (1.21.1): StatCollector -> I18n; StringUtils.func_76337_a replicado localmente.
public class PizzaStatEffect implements PizzaEffect {
   public final StatEffect effect;
   public final int duration;
   public final int amplifier;

   public PizzaStatEffect(StatEffect effect, int duration, int amplifier) {
      this.effect = effect;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public PizzaStatEffect(StatEffect effect, int duration) {
      this(effect, duration, 0);
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      StatusEffect e = StatusEffect.get(entity, this.effect);
      int t = this.duration * (1 + amplified);
      if (e != null) {
         t += e.duration;
      }

      StatusEffect.add(entity, this.effect, t, this.amplifier);
   }

   @Override
   public boolean isNegative() {
      return this.effect.isNegative();
   }

   @Override
   public String getDescription(int amplified) {
      String s = this.effect.getLocalizedName().trim();
      int i = this.duration * (1 + amplified);
      if (this.amplifier > 0) {
         s = s + " " + I18n.get("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + ticksToElapsedTime(i) + ")";
      }

      return (this.effect.isNegative() ? ChatFormatting.RED : ChatFormatting.GRAY) + s;
   }

   // fiel: StringUtils.func_76337_a (ticksToElapsedTime) original — "5s" / "2m 5s"
   private static String ticksToElapsedTime(int ticks) {
      int i = ticks / 20;
      int j = i / 60;
      i %= 60;
      return j > 0 ? j + "m " + i + "s" : i + "s";
   }
}
