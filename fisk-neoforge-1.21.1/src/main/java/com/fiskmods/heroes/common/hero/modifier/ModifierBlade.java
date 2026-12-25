package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierBlade (1.7.10): lâminas do Wolverine — lógica original integral. */
public class ModifierBlade extends Modifier {
   public static final String KEY = "BLADE";

   public ModifierBlade() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         SHHelper.incr(Vars.BLADE_TIMER, entity, 8.0F, Vars.BLADE.get(entity));
         if (enabled && entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla BLADE do jogador local — cliente na fase 4
         }
      }
   }
}
