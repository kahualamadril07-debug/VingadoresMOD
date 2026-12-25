package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierPotionImmunity (1.7.10): imunidade a poções — lógica original integral (ids vanilla -> holders 1.21.1). */
public class ModifierPotionImmunity extends Modifier {
   public ModifierPotionImmunity() {
      this.setFormatting(
         e -> Stream.of(e.get(PowerProperty.POTION_EFFECTS))
            .map(id -> {
               var effect = BuiltInRegistries.MOB_EFFECT.byId(id);
               return effect != null ? Component.translatable(effect.getDescriptionId()).getString() : String.valueOf(id);
            })
            .collect(Collectors.toList())
      );
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.START && enabled) {
         Integer[] ids = entry.get(PowerProperty.POTION_EFFECTS);

         for (int id : ids) {
            // fiel: entity.removePotionEffect(id) — 1.21.1: holder do MobEffect por id numérico
            var effect = BuiltInRegistries.MOB_EFFECT.byId(id);
            if (effect != null) {
               entity.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect));
            }
         }
      }
   }
}
