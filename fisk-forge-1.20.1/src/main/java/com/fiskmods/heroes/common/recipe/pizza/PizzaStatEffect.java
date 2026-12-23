package com.fiskmods.heroes.common.recipe.pizza;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.world.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;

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
         s = s + " " + Language.translateToLocal("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + StringUtils.ticksToElapsedTime(i) + ")";
      }

      return (this.effect.isNegative() ? EnumChatFormatting.RED : EnumChatFormatting.GRAY) + s;
   }
}
