package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ModifierFireResistance extends Modifier {
   public ModifierFireResistance() {
      this.setFormatting("power.property.generic.time", PowerProperty.DURATION, t -> ItemStack.field_111284_a.format(t.intValue() / 20.0F));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         entity.fireResistance = entry.get(PowerProperty.DURATION);
      }
   }

   @Override
   public void onRemoved(LivingEntity entity, Hero hero, ModifierEntry entry) {
      entity.fireResistance = 1;
   }
}
