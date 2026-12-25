package com.fiskmods.heroes.common.data.effect;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de StatEffectSpeedSickness (1.7.10): enjoo de velocidade — lógica original integral. */
public class StatEffectSpeedSickness extends StatEffect {
   public StatEffectSpeedSickness(boolean negative) {
      super(negative);
   }

   @Override
   public boolean canRemain(LivingEntity entity, StatusEffect status) {
      return !StatusEffect.has(entity, StatEffect.VELOCITY_9);
   }
}
