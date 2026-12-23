package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;

public class ModifierPotionRetention extends Modifier {
   public ModifierPotionRetention() {
      this.setFormatting(
         e -> Stream.of(e.get(PowerProperty.POTION_EFFECTS))
            .map(t -> StatCollector.func_74838_a(Potion.field_76425_a[t].func_76393_a()))
            .collect(Collectors.toList())
      );
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.START && enabled && entity.field_70173_aa % 2 > 0) {
         Integer[] var6 = entry.get(PowerProperty.POTION_EFFECTS);
         int var7 = var6.length;

         for (int var8 = 0; var8 < var7; var8++) {
            int id = var6[var8];
            PotionEffect effect = entity.func_70660_b(Potion.field_76425_a[id]);
            if (effect != null) {
               effect.func_76452_a(new PotionEffect(effect.func_76456_a(), effect.func_76459_b() + 1));
            }
         }
      }
   }
}
