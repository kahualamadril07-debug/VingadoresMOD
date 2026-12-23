package com.fiskmods.heroes.common.recipe.pizza;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.StringUtil;

public class PizzaPotionEffect implements PizzaEffect {
   public final MobEffect potion;
   public final int duration;
   public final int amplifier;

   public PizzaPotionEffect(MobEffect potion, int duration, int amplifier) {
      this.potion = potion;
      this.duration = duration;
      this.amplifier = amplifier;
   }

   public PizzaPotionEffect(MobEffect potion, int duration) {
      this(potion, duration, 0);
   }

   @Override
   public void execute(LivingEntity entity, Nutrition nutrition, int amplified) {
      MobEffectInstance effect = entity.getActivePotionEffect(this.potion);
      int t = this.duration * (1 + amplified);
      if (effect != null) {
         t += effect.getDuration();
      }

      entity.addPotionEffect(new MobEffectInstance(this.potion.id, t, this.amplifier));
   }

   @Override
   public boolean isNegative() {
      return this.potion.isBadEffect();
   }

   @Override
   public String getDescription(int amplified) {
      String s = Language.translateToLocal(this.potion.getName()).trim();
      int i = this.duration * (1 + amplified);
      if (this.amplifier > 0) {
         s = s + " " + Language.translateToLocal("potion.potency." + this.amplifier).trim();
      }

      if (i > 20) {
         s = s + " (" + StringUtils.ticksToElapsedTime(i) + ")";
      }

      return (this.potion.isBadEffect() ? EnumChatFormatting.RED : EnumChatFormatting.GRAY) + s;
   }
}
