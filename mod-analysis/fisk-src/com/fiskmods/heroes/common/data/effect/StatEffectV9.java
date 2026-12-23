package com.fiskmods.heroes.common.data.effect;

import net.minecraft.entity.EntityLivingBase;

public class StatEffectV9 extends StatEffect {
   public StatEffectV9(boolean negative) {
      super(negative);
   }

   @Override
   public void onRemoved(EntityLivingBase entity, StatusEffect status, boolean expired) {
      if (expired) {
         StatusEffect.add(entity, StatEffect.SPEED_SICKNESS, 32767, status.amplifier);
      }
   }
}
