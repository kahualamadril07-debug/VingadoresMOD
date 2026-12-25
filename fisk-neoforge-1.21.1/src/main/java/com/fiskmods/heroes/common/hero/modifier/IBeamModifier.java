package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de IBeamModifier (1.7.10): modificadores de feixe (heat vision, charged beam, energy projection). */
public interface IBeamModifier {
   default float getBeamLength(LivingEntity entity, Hero hero, ModifierEntry entry) {
      return 0.0F;
   }
}
