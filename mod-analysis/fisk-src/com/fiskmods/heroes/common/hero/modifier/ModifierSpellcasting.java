package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.spell.Spell;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MathHelper;

public class ModifierSpellcasting extends Modifier {
   public static final String KEY = "SPELL_MENU";

   public ModifierSpellcasting() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         if (enabled && (MinecraftServer.func_71276_C() == null || MinecraftServer.func_71276_C().func_71262_S() || entity.field_70170_p.field_72995_K)) {
            entry.get(PowerProperty.SPELLS).forEach(Spell::onUpdate);
         }

         float f = Vars.SPELLCAST_TIMER.get(entity);
         f += (Vars.SPELL_FRACTION.get(entity) - f) / 4.0F;
         Vars.SPELLCAST_TIMER.set(entity, MathHelper.func_76131_a(f, 0.0F, 1.0F));
      }
   }
}
