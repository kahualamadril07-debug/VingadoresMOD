package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Cooldown;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierCooldown (1.7.10): cooldown de poderes — lógica original integral. */
public class ModifierCooldown extends Modifier {
   public ModifierCooldown() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         Cooldown c = entry.get(PowerProperty.COOLDOWN);
         if (c.cooldown.hasResult() && c.toggle.hasResult()) {
            if (c.duration < 0) {
               c.cooldown.get().set(entity, 0.0F);
            } else {
               DataVar<Float> cooldown = c.cooldown.get();
               boolean flag = c.toggle.get(entity);
               float f = cooldown.get(entity);
               if (flag && f < 1.0F) {
                  if (f <= 0.0F) {
                     entry.dispatchSoundAtEntity(entity, SoundTrigger.START);
                  }

                  if ((f += 1.0F / c.duration) >= 1.0F && c.toggle.disable(entity) && entity.level().isClientSide()) {
                     entry.dispatchSoundAtEntity(entity, SoundTrigger.TIMEOUT);
                  }
               } else if (!flag && f > 0.0F && (f -= 1.0F / c.duration * c.recovery) <= 0.0F && entity.level().isClientSide()) {
                  entry.dispatchSoundAtEntity(entity, SoundTrigger.RECOVER);
               }

               cooldown.set(entity, Mth.clamp(f, 0.0F, 1.0F));
            }
         }
      }
   }
}
