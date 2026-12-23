package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.DamageBonus;
import com.fiskmods.heroes.util.FiskServerUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierDamageBonus extends Modifier {
   public ModifierDamageBonus() {
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (!entity.field_70170_p.field_72995_K && FiskServerUtils.isMeleeDamage(source)) {
         DamageBonus bonus = entry.get(PowerProperty.DAMAGE_BONUS);
         float f;
         if (bonus.data.hasResult() && (f = bonus.data.get(entity)) > 0.0F) {
            if (bonus.uses >= 0) {
               bonus.data.set(entity, (float)((int)(f * bonus.uses - 1.0F)) / bonus.uses).sync();
            }

            amount += entry.get(PowerProperty.AMOUNT) * f;
         }
      }

      return amount;
   }
}
