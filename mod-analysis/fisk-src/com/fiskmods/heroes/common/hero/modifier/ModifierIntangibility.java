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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierIntangibility extends Modifier {
   public static final String KEY = "INTANGIBILITY";

   public ModifierIntangibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INTANGIBLE.get(t), 3, 0));
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.INTANGIBLE.get(entity);
         if (flag) {
            flag = this.isActive(entity);
            entity.field_70145_X = flag;
            if (flag) {
               entity.func_70050_g(entity.func_70086_ai() + 1);
            }
         }

         SHHelper.incr(Vars.INTANGIBILITY_TIMER, entity, 10.0F, flag);
         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            boolean flag1 = hero.isKeyPressed(entity, "INTANGIBILITY");
            Vars.INTANGIBLE.set(entity, flag1).sync();
            if (flag != flag1) {
               SHClientUtils.reloadRenderers();
            }
         }
      }
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      if (!Vars.INTANGIBLE.get(entity) || !this.isActive(entity)) {
         return true;
      } else {
         return !entry.get(PowerProperty.IS_ABSOLUTE)
            ? source != DamageSource.field_76368_d
            : !FiskServerUtils.isMeleeDamage(source)
               && !FiskServerUtils.isProjectileDamage(source)
               && !source.func_76357_e()
               && source != DamageSource.field_76368_d;
      }
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return entry.get(PowerProperty.IS_ABSOLUTE) && Vars.INTANGIBLE.get(entity) && this.isActive(entity) && FiskServerUtils.isMeleeDamage(source)
         ? 0.0F
         : amount;
   }

   @Override
   public boolean isActive(EntityLivingBase entity) {
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT) && Rule.ALLOW_INTANGIBILITY.getHero(entity);
   }
}
