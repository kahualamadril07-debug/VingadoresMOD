package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.spell.Spell;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierSpellcasting (1.7.10): conjuração de magias (Doutor Estranho) — lógica original integral. */
public class ModifierSpellcasting extends Modifier {
   public static final String KEY = "SPELL_MENU";

   public ModifierSpellcasting() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END) {
         if (enabled && (ServerLifecycleHooks.getCurrentServer() == null || ServerLifecycleHooks.getCurrentServer().isSingleplayer() || entity.level().isClientSide())) {
            entry.get(PowerProperty.SPELLS).forEach(Spell::onUpdate);
         }

         float f = Vars.SPELLCAST_TIMER.get(entity);
         f += (Vars.SPELL_FRACTION.get(entity) - f) / 4.0F;
         Vars.SPELLCAST_TIMER.set(entity, Mth.clamp(f, 0.0F, 1.0F));
      }
   }
}
