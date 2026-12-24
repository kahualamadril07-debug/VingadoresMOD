package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.effect.EntityEnergyDischarge;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierEnergyManipulation extends Modifier {
   public static final String FUNC_DISCHARGE = "canDischargeEnergy";
   public static final String KEY = "CHARGE_ENERGY";

   public ModifierEnergyManipulation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int ticks = entry.get(PowerProperty.CHARGE_TIME);
         SHHelper.incr(Vars.ENERGY_CHARGE, entity, ticks, ticks * 4, Vars.ENERGY_CHARGING.get(entity));
         if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.ENERGY_CHARGING.set(entity, entity.swingProgressInt == 0 && hero.isKeyPressed(entity, "CHARGE_ENERGY")).sync();
         }
      }
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (FiskServerUtils.isMeleeDamage(source) && !entity.level.isClientSide) {
         float f = Vars.ENERGY_CHARGE.get(entity);
         if (f > 0.0F) {
            entity.level.addFreshEntity(new EntityEnergyDischarge(entity.level, entity, target, Vectors.centerOf(target), 3));
            Vars.ENERGY_CHARGE.set(entity, 0.0F).sync();
            amount += Rule.DMG_ENERGYCHARGEBONUS.get(entity, hero) * f;
         }
      }

      return amount;
   }
}
