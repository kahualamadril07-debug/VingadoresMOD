package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;

public class ModifierShapeShifting extends Modifier {
   public ModifierShapeShifting() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         if ((int)(Vars.SHAPE_SHIFT_TIMER.get(entity) * 100.0F) / 100.0F == 0.5F) {
            String nextDisguise = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (nextDisguise == null || !nextDisguise.isEmpty()) {
               Vars.DISGUISE.set(entity, nextDisguise);
            }
         }

         SHHelper.incr(Vars.SHAPE_SHIFT_TIMER, entity, 50.0F, Vars.SHAPE_SHIFTING.get(entity));
         if (Vars.DISGUISE.get(entity) != null && Vars.DISGUISE.get(entity).isEmpty()) {
            Vars.DISGUISE.set(entity, null);
         }
      }
   }
}
