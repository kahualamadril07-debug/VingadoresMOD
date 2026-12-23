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
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

public class ModifierEnergyManipulation extends Modifier {
   public static final String FUNC_DISCHARGE = "canDischargeEnergy";
   public static final String KEY = "CHARGE_ENERGY";

   public ModifierEnergyManipulation() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int ticks = entry.get(PowerProperty.CHARGE_TIME);
         SHHelper.incr(Vars.ENERGY_CHARGE, entity, ticks, ticks * 4, Vars.ENERGY_CHARGING.get(entity));
         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.ENERGY_CHARGING.set(entity, entity.field_110158_av == 0 && hero.isKeyPressed(entity, "CHARGE_ENERGY")).sync();
         }
      }
   }

   @Override
   public float damageDealt(
      EntityLivingBase entity, EntityLivingBase target, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (FiskServerUtils.isMeleeDamage(source) && !entity.field_70170_p.field_72995_K) {
         float f = Vars.ENERGY_CHARGE.get(entity);
         if (f > 0.0F) {
            entity.field_70170_p.func_72838_d(new EntityEnergyDischarge(entity.field_70170_p, entity, target, Vectors.centerOf(target), 3));
            Vars.ENERGY_CHARGE.set(entity, 0.0F).sync();
            amount += Rule.DMG_ENERGYCHARGEBONUS.get(entity, hero) * f;
         }
      }

      return amount;
   }
}
