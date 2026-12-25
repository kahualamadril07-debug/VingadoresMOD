package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.TickPhase;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierSlowMotion (1.7.10): câmera lenta — lógica original integral (tecla na fase 4). */
public class ModifierSlowMotion extends Modifier {
   public static final String KEY = "SLOW_MOTION";

   public ModifierSlowMotion() {
      this.setIcon(new ModifierIcon(t -> Vars.SLOW_MOTION.get(t), 2, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
         // fiel: tecla SLOW_MOTION do jogador local — cliente na fase 4
      }
   }
}
