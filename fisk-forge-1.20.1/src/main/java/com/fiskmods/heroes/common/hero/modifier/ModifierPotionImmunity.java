package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import com.fiskmods.heroes.common.compat.I18n;

public class ModifierPotionImmunity extends Modifier {
   public ModifierPotionImmunity() {
      this.setFormatting(
         e -> Stream.of(e.get(PowerProperty.POTION_EFFECTS))
            .map(t -> Language.translateToLocal(MobEffect.potionTypes[t].getName()))
            .collect(Collectors.toList())
      );
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.START && enabled) {
         Integer[] var6 = entry.get(PowerProperty.POTION_EFFECTS);
         int var7 = var6.length;

         for (int var8 = 0; var8 < var7; var8++) {
            int id = var6[var8];
            entity.removePotionEffect(id);
         }
      }
   }
}
