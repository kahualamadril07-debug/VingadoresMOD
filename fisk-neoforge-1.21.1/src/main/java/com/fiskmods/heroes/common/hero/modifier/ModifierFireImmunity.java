package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierFireImmunity (1.7.10): imunidade a fogo (Tocha Humana) — lógica original integral. */
public class ModifierFireImmunity extends Modifier {
   public ModifierFireImmunity() {
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (source.is(DamageTypeTags.IS_FIRE) && this.isActive(entity)) {
         entity.clearFire(); // fiel: func_70066_B()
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
