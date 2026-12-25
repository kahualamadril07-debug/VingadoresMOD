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
import net.minecraft.world.effect.MobEffectInstance;

/** Port fiel de ModifierPotionRetention (1.7.10): retenção de poções — lógica original integral. */
public class ModifierPotionRetention extends Modifier {
   public ModifierPotionRetention() {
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
      if (phase == TickPhase.START && enabled && entity.tickCount % 2 > 0) {
         Integer[] ids = entry.get(PowerProperty.POTION_EFFECTS);

         for (int id : ids) {
            var effect = BuiltInRegistries.MOB_EFFECT.byId(id);
            if (effect != null) {
               MobEffectInstance inst = entity.getEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect));
               if (inst != null) {
                  // fiel: renova a duração do efeito em +1 tick (func_76452_a ampliar)
                  entity.removeEffect(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect));
                  entity.addEffect(new MobEffectInstance(BuiltInRegistries.MOB_EFFECT.wrapAsHolder(effect), inst.getDuration() + 1, inst.getAmplifier(), inst.isAmbient(), inst.isVisible()));
               }
            }
         }
      }
   }
}
