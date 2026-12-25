package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.effect.StatEffect;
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

/** Port fiel de ModifierShadowForm (1.7.10): forma de sombra (Marte) — lógica original integral. */
public class ModifierShadowForm extends Modifier {
   public static final String KEY = "SHADOWFORM";

   public ModifierShadowForm() {
      this.setIcon(new ModifierIcon(t -> Vars.SHADOWFORM.get(t), 6, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         boolean flag = Vars.SHADOWFORM.get(entity);
         if (enabled) {
            if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla SHADOWFORM + reloadRenderers — cliente na fase 4
            }

            if (flag) {
               entity.clearFire(); // fiel: func_70066_B() = extinção do fogo
               if (entity.level().isClientSide()) {
                  entity.setInvisible(true); // fiel: func_82142_c(true)
               }
               // fiel: visibilidade para outros jogadores (canPlayerSeeMartianInvis) — cliente na fase 4
            }
         }

         SHHelper.incr(Vars.SHADOWFORM_TIMER, entity, 5.0F, flag);
      }
   }

   @Override
   public boolean canTakeDamage(LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount) {
      return Vars.SHADOWFORM.get(entity) && this.isActive(entity)
         ? !source.is(DamageTypes.FELL_OUT_OF_WORLD)
            && !FiskServerUtils.isMeleeDamage(source)
            && !FiskServerUtils.isProjectileDamage(source)
            && !source.is(DamageTypeTags.IS_FIRE)
            && !source.is(DamageTypeTags.BYPASSES_ARMOR)
         : true;
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      // fiel: dano mágico dobrado (1.7.10 source.isMagicDamage())
      boolean magic = source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC);
      return magic && Vars.SHADOWFORM.get(entity) ? amount * 2.0F : amount;
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      return Vars.SHADOWFORM.get(entity) && FiskServerUtils.isMeleeDamage(source) ? 0.0F : amount;
   }

   @Override
   public boolean isActive(LivingEntity entity) {
      return !StatEffect.has(entity, StatEffect.PHASE_SUPPRESSANT);
   }
}
