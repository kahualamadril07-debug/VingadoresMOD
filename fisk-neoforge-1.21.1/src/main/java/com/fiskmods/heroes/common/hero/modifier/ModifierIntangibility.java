package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierIntangibility (1.7.10): intangibilidade (Visão) — lógica original integral. */
public class ModifierIntangibility extends Modifier {
   public static final String KEY = "INTANGIBILITY";

   public ModifierIntangibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INTANGIBLE.get(t), 3, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         boolean flag = Vars.INTANGIBLE.get(entity);
         if (flag) {
            flag = this.isActive(entity);
            entity.noPhysics = flag; // fiel: field_70145_X = noPhysics
            if (flag) {
               entity.setAirSupply(entity.getAirSupply() + 1); // fiel: func_70050_g(ar+1)
            }
         }

         SHHelper.incr(Vars.INTANGIBILITY_TIMER, entity, 10.0F, flag);
         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla INTANGIBILITY + reloadRenderers — cliente na fase 4
         }
      }
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (!Vars.INTANGIBLE.get(entity) || !this.isActive(entity)) {
         return true;
      } else if (!entry.get(PowerProperty.IS_ABSOLUTE)) {
         // fiel: 1.7.10 source != DamageSource.outOfWorld() -> 1.21.1 fellOutOfWorld
         return !source.is(DamageTypes.FELL_OUT_OF_WORLD);
      } else {
         return !FiskServerUtils.isMeleeDamage(source)
            && !FiskServerUtils.isProjectileDamage(source)
            && !source.is(DamageTypeTags.BYPASSES_ARMOR)
            && !source.is(DamageTypes.FELL_OUT_OF_WORLD);
      }
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return entry.get(PowerProperty.IS_ABSOLUTE) && Vars.INTANGIBLE.get(entity) && this.isActive(entity) && FiskServerUtils.isMeleeDamage(source)
         ? 0.0F
         : amount;
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return !StatEffect.has(entity, StatEffect.PHASE_SUPPRESSANT) && Rule.ALLOW_INTANGIBILITY.getHero(entity);
   }
}
