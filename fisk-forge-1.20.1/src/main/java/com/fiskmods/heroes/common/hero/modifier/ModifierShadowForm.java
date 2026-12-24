package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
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

public class ModifierShadowForm extends Modifier {
   public static final String KEY = "SHADOWFORM";

   public ModifierShadowForm() {
      this.setIcon(new ModifierIcon(t -> Vars.SHADOWFORM.get(t), 6, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.SHADOWFORM.get(entity);
         if (enabled) {
            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               boolean flag1 = hero.isKeyPressed(entity, "SHADOWFORM");
               Vars.SHADOWFORM.set(entity, flag1).sync();
               if (flag != flag1) {
                  SHClientUtils.reloadRenderers();
               }
            }

            if (flag) {
               entity.extinguish();
               if (entity.level.isClientSide && !FiskHeroes.proxy.isClientPlayer(entity)) {
                  entity.setInvisible(!SHHelper.canPlayerSeeMartianInvis(FiskHeroes.proxy.getPlayer()));
               } else {
                  entity.setInvisible(true);
               }
            }
         }

         SHHelper.incr(Vars.SHADOWFORM_TIMER, entity, 5.0F, flag);
      }
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      return Vars.SHADOWFORM.get(entity) && this.isActive(entity)
         ? source != DamageSource.inWall
            && !FiskServerUtils.isMeleeDamage(source)
            && !FiskServerUtils.isProjectileDamage(source)
            && !source.isFireDamage()
            && !source.canHarmInCreative()
         : true;
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return source.isExplosion() && Vars.SHADOWFORM.get(entity) ? amount * 2.0F : amount;
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return Vars.SHADOWFORM.get(entity) && FiskServerUtils.isMeleeDamage(source) ? 0.0F : amount;
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT);
   }
}
