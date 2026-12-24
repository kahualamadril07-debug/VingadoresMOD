package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierIntangibility extends Modifier {
   public static final String KEY = "INTANGIBILITY";

   public ModifierIntangibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INTANGIBLE.get(t), 3, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.INTANGIBLE.get(entity);
         if (flag) {
            flag = this.isActive(entity);
            entity.noClip = flag;
            if (flag) {
               entity.setAir(entity.getAir() + 1);
            }
         }

         SHHelper.incr(Vars.INTANGIBILITY_TIMER, entity, 10.0F, flag);
         if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            boolean flag1 = hero.isKeyPressed(entity, "INTANGIBILITY");
            Vars.INTANGIBLE.set(entity, flag1).sync();
            if (flag != flag1) {
               SHClientUtils.reloadRenderers();
            }
         }
      }
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (!Vars.INTANGIBLE.get(entity) || !this.isActive(entity)) {
         return true;
      } else {
         return !entry.get(PowerProperty.IS_ABSOLUTE)
            ? source != DamageSource.inWall
            : !FiskServerUtils.isMeleeDamage(source)
               && !FiskServerUtils.isProjectileDamage(source)
               && !source.canHarmInCreative()
               && source != DamageSource.inWall;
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
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT) && Rule.ALLOW_INTANGIBILITY.getHero(entity);
   }
}
