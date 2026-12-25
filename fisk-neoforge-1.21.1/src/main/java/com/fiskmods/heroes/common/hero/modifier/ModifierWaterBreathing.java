package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierWaterBreathing (1.7.10): respiração aquática — lógica original integral. */
public class ModifierWaterBreathing extends Modifier {
   public ModifierWaterBreathing() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         entity.setAirSupply(300); // fiel: func_70050_g(300)
      }
   }
}
