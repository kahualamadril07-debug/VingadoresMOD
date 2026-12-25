package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierShield (1.7.10): escudo — lógica original integral (teclas de cliente na fase 4). */
public class ModifierShield extends Modifier {
   public static final String KEY = "SHIELD";

   public ModifierShield() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         if (enabled && entity.level().isClientSide()) {
            boolean flag = false; // fiel: tecla de bloqueio do Minecraft — cliente na fase 4
            if (!entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla SHIELD do jogador local — cliente na fase 4
            }

            Vars.SHIELD_BLOCKING.set(entity, flag).sync();
         }

         SHHelper.incr(Vars.SHIELD_TIMER, entity, 10.0F, Vars.SHIELD.get(entity));
         SHHelper.incr(Vars.SHIELD_BLOCKING_TIMER, entity, 5.0F, Vars.SHIELD_BLOCKING.get(entity));
      }
   }
}
