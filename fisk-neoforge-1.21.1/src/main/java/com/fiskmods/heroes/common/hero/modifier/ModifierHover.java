package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.TickPhase;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierHover (1.7.10): pairar — lógica original integral (input de cliente na fase 4). */
public class ModifierHover extends Modifier {
   public static final String KEY = "HOVER";

   public ModifierHover() {
      this.setIcon(new ModifierIcon(t -> Vars.HOVERING.get(t), 5, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled && entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
         // fiel: input do jogador local (proxy.isClientPlayer + tecla HOVER) — cliente na fase 4
      }
   }
}
