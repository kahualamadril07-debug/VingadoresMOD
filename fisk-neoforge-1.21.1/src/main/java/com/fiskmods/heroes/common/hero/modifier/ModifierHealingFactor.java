package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierHealingFactor (1.7.10): fator de cura (Wolverine) — lógica original integral. */
public class ModifierHealingFactor extends Modifier {
   public ModifierHealingFactor() {
      this.setFormatting("power.property.delay", PowerProperty.DELAY, t -> String.format("%.1f", t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      short s;
      if (phase == TickPhase.END
         && enabled
         && entity.getHealth() < entity.getMaxHealth()
         && (s = Vars.TIME_SINCE_DAMAGED.get(entity)) >= entry.get(PowerProperty.DELAY)) {
         entity.heal(1.0F); // fiel: func_70691_i(1.0F)
         if (!entity.level().isClientSide() && s == entry.get(PowerProperty.DELAY)) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.HEAL);
         }
      }
   }
}
