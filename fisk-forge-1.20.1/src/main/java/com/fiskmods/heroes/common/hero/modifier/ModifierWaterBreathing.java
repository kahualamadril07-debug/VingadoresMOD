package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;

public class ModifierWaterBreathing extends Modifier {
   public ModifierWaterBreathing() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         entity.setAir(300);
      }
   }
}
