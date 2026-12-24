package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;

public class ModifierCryoCharge extends Modifier {
   public static final String KEY = "CHARGE_ICE";

   public ModifierCryoCharge() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         boolean flag = Vars.CRYO_CHARGING.get(entity);
         SHHelper.incr(Vars.CRYO_CHARGE, entity, 20.0F, flag, false);
         if (entry.get(PowerProperty.IS_TOGGLE)) {
            if (flag && Vars.CRYO_CHARGE.get(entity) >= 1.0F) {
               Vars.CRYO_CHARGING.set(entity, false);
            }
         } else if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity)) {
            Vars.CRYO_CHARGING.set(entity, hero.isKeyPressed(entity, "CHARGE_ICE") && Vars.CRYO_CHARGE.get(entity) < 1.0F).sync();
         }
      }
   }
}
