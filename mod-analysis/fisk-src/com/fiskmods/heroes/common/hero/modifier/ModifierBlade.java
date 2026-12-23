package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;

public class ModifierBlade extends Modifier {
   public static final String KEY = "BLADE";

   public ModifierBlade() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         SHHelper.incr(Vars.BLADE_TIMER, entity, 8.0F, Vars.BLADE.get(entity));
         if (enabled && entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.BLADE.set(entity, hero.isKeyPressed(entity, "BLADE")).sync();
         }
      }
   }
}
