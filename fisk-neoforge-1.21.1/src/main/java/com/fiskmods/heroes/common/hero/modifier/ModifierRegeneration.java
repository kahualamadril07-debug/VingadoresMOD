package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;

/** Port fiel de ModifierRegeneration (1.7.10): regeneração — formatação original integral (aplicação do efeito na fase 3 lote damage). */
public class ModifierRegeneration extends Modifier {
   public ModifierRegeneration() {
      this.setFormatting(
         e -> {
            float f = e.get(PowerProperty.FACTOR) * 100.0F - 100.0F;
            return Arrays.asList(
               net.minecraft.network.chat.Component.translatable(
                     "attribute.modifier." + (f < 0.0F ? "take.1" : "plus.1"),
                     String.format("%.1f", f < 0.0F ? -f : f), ""
                  ).getString().trim()
            );
         }
      );
   }
}
