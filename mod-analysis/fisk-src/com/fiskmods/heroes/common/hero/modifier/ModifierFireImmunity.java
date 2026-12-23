package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierFireImmunity extends Modifier {
   public ModifierFireImmunity() {
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (source.func_76347_k() && this.isActive(entity)) {
         entity.func_70066_B();
         return false;
      } else {
         return true;
      }
   }

   @Override
   public boolean isActive(EntityLivingBase entity) {
      return Vars.METAL_HEAT_COOLDOWN.get(entity) <= 0;
   }
}
