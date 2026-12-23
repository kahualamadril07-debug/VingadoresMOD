package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierFireImmunity extends Modifier {
   public ModifierFireImmunity() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (source.isFireDamage() && this.isActive(entity)) {
         entity.extinguish();
         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return Vars.METAL_HEAT_COOLDOWN.get(entity) <= 0;
   }
}
