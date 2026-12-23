package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.util.StringUtils;

public class PizzaPotionEffect implements PizzaEffect {
   public final Potion potion;
   public final int duration;
   public final int amplifier;

   public PizzaPotionEffect(Potion potion, int duration, int amplifier) {
      this.potion = potion;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public PizzaPotionEffect(Potion potion, int duration) {
      this(potion, duration, 0);
   }

   @Override
   public void execute(EntityLivingBase entity, Nutrition nutrition, int amplified) {
      PotionEffect effect = entity.func_70660_b(this.potion);
      int t = this.duration * (1 + amplified);
      if (effect != null) {
         t += effect.func_76459_b();
      }

      entity.func_70690_d(new PotionEffect(this.potion.field_76415_H, t, this.amplifier));
   }

   @Override
   public boolean isNegative() {
      return this.potion.func_76398_f();
   }

   @Override
   public String getDescription(int amplified) {
      String s = StatCollector.func_74838_a(this.potion.func_76393_a()).trim();
      int i = this.duration * (1 + amplified);
      if (this.amplifier > 0) {
         s = s + " " + StatCollector.func_74838_a("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + StringUtils.func_76337_a(i) + ")";
      }

      return (this.potion.func_76398_f() ? EnumChatFormatting.RED : EnumChatFormatting.GRAY) + s;
   }
}
