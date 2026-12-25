package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierInvisibility (1.7.10): invisibilidade — lógica original integral (partes cliente na fase 4). */
public class ModifierInvisibility extends Modifier {
   public static final String KEY = "INVISIBILITY";

   public ModifierInvisibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INVISIBLE.get(t), 4, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         boolean flag = Vars.INVISIBLE.get(entity);
         if (enabled) {
            if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
               // fiel: tecla INVISIBILITY do jogador local — cliente na fase 4
            }

            if (flag) {
               if (entity.level().isClientSide()) {
                  entity.setInvisible(true);
               }
               // fiel: visibilidade para outros jogadores (canPlayerSeeMartianInvis) — cliente na fase 4
            }
         }

         SHHelper.incr(Vars.INVISIBILITY_TIMER, entity, 10.0F, flag);
      }
   }
}
