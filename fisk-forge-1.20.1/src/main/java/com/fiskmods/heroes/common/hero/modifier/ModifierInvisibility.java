package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import net.minecraft.world.entity.LivingEntity;

public class ModifierInvisibility extends Modifier {
   public static final String KEY = "INVISIBILITY";

   public ModifierInvisibility() {
      this.setIcon(new ModifierIcon(t -> Vars.INVISIBLE.get(t), 4, 0));
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         boolean flag = Vars.INVISIBLE.get(entity);
         if (enabled) {
            if (entity.level.isClientSide && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
               Vars.INVISIBLE.set(entity, hero.isKeyPressed(entity, "INVISIBILITY")).sync();
            }

            if (flag) {
               if (entity.level.isClientSide && !FiskHeroes.proxy.isClientPlayer(entity)) {
                  entity.setInvisible(!SHHelper.canPlayerSeeMartianInvis(FiskHeroes.proxy.getPlayer()));
               } else {
                  entity.setInvisible(true);
               }
            }
         }

         SHHelper.incr(Vars.INVISIBILITY_TIMER, entity, 10.0F, flag);
      }
   }
}
