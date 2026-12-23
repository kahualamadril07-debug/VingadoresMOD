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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierShadowForm extends Modifier {
   public static final String KEY = "SHADOWFORM";

   public ModifierShadowForm() {
      this.setIcon(new ModifierIcon(t -> Vars.SHADOWFORM.get(t), 6, 0));
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.SHADOWFORM.get(entity);
         if (enabled) {
            if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               boolean flag1 = hero.isKeyPressed(entity, "SHADOWFORM");
               Vars.SHADOWFORM.set(entity, flag1).sync();
               if (flag != flag1) {
                  SHClientUtils.reloadRenderers();
               }
            }

            if (flag) {
               entity.func_70066_B();
               if (entity.field_70170_p.field_72995_K && !FiskHeroes.proxy.isClientPlayer(entity)) {
                  entity.func_82142_c(!SHHelper.canPlayerSeeMartianInvis(FiskHeroes.proxy.getPlayer()));
               } else {
                  entity.func_82142_c(true);
               }
            }
         }

         SHHelper.incr(Vars.SHADOWFORM_TIMER, entity, 5.0F, flag);
      }
   }

   @Override
   public boolean canTakeDamage(EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      return Vars.SHADOWFORM.get(entity) && this.isActive(entity)
         ? source != DamageSource.field_76368_d
            && !FiskServerUtils.isMeleeDamage(source)
            && !FiskServerUtils.isProjectileDamage(source)
            && !source.func_76347_k()
            && !source.func_76357_e()
         : true;
   }

   @Override
   public float damageTaken(
      EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return source.func_94541_c() && Vars.SHADOWFORM.get(entity) ? amount * 2.0F : amount;
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return Vars.SHADOWFORM.get(entity) && FiskServerUtils.isMeleeDamage(source) ? 0.0F : amount;
   }

   @Override
   public boolean isActive(EntityLivingBase entity) {
      return !StatusEffect.has(entity, StatEffect.PHASE_SUPPRESSANT);
   }
}
