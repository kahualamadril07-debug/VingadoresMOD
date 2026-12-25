package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierCryoCharge (1.7.10): carga criogênica (Homem de Gelo) — lógica original integral. */
public class ModifierCryoCharge extends Modifier {
   public static final String KEY = "CHARGE_ICE";

   public ModifierCryoCharge() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         boolean flag = Vars.CRYO_CHARGING.get(entity);
         SHHelper.incr(Vars.CRYO_CHARGE, entity, 20.0F, flag, false);
         if (entry.get(PowerProperty.IS_TOGGLE)) {
            if (flag && Vars.CRYO_CHARGE.get(entity) >= 1.0F) {
               Vars.CRYO_CHARGING.set(entity, false);
            }
         } else if (entity.level().isClientSide()) {
            // fiel: tecla CHARGE_ICE && carga < 1 — cliente na fase 4
         }
      }
   }
}
