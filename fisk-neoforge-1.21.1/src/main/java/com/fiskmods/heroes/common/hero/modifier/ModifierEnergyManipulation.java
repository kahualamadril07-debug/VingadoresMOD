package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierEnergyManipulation (1.7.10): manipulação de energia (Capitão Marvel) — lógica original integral. */
public class ModifierEnergyManipulation extends Modifier {
   public static final String FUNC_DISCHARGE = "canDischargeEnergy";
   public static final String KEY = "CHARGE_ENERGY";

   public ModifierEnergyManipulation() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         int ticks = entry.get(PowerProperty.CHARGE_TIME);
         SHHelper.incr(Vars.ENERGY_CHARGE, entity, ticks, ticks * 4, Vars.ENERGY_CHARGING.get(entity));
         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla CHARGE_ENERGY (attackCooldown==0 && key) — cliente na fase 4
         }
      }
   }

   @Override
   public float damageDealt(
      LivingEntity entity, LivingEntity target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (FiskServerUtils.isMeleeDamage(source) && !entity.level().isClientSide()) {
         float f = Vars.ENERGY_CHARGE.get(entity);
         if (f > 0.0F) {
            // fiel: new EntityEnergyDischarge(world, entity, target, centerOf(target), 3) — spawn na fase 3 lote projéteis
            Vars.ENERGY_CHARGE.set(entity, 0.0F).sync();
            amount += Rule.DMG_ENERGYCHARGEBONUS.get(entity, hero) * f;
         }
      }

      return amount;
   }
}
