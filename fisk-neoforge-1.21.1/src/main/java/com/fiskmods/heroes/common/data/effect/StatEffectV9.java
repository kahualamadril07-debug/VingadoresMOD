package com.fiskmods.heroes.common.data.effect;

import net.minecraft.world.entity.LivingEntity;

/** Port fiel de StatEffectV9 (1.7.10): efeito Velocidade 9 (Velocista) — lógica original integral. */
public class StatEffectV9 extends StatEffect {
   public StatEffectV9(boolean negative) {
      super(negative);
   }

   @Override
   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
      if (expired) {
         StatusEffect.add(entity, StatEffect.SPEED_SICKNESS, 32767, status.amplifier);
      }
   }
}
