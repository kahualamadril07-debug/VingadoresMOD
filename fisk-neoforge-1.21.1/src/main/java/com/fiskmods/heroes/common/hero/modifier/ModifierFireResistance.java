package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierFireResistance (1.7.10): resistência a fogo — lógica original integral. */
public class ModifierFireResistance extends Modifier {
   public ModifierFireResistance() {
      this.setFormatting("power.property.generic.time", PowerProperty.DURATION, t -> String.format("%.1f", t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         entity.setRemainingFireTicks(entry.get(PowerProperty.DURATION)); // fiel: field_70174_ab
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, Hero hero, ModifierEntry entry) {
      entity.setRemainingFireTicks(1); // fiel: field_70174_ab = 1
   }
}
