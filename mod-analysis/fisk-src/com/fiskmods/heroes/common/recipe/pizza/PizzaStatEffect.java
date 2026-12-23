package com.fiskmods.heroes.common.recipe.pizza;

import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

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
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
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
         s = s + " " + StatCollector.func_74838_a("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + StringUtils.func_76337_a(i) + ")";
      }

      return (this.effect.isNegative() ? EnumChatFormatting.RED : EnumChatFormatting.GRAY) + s;
   }
}
