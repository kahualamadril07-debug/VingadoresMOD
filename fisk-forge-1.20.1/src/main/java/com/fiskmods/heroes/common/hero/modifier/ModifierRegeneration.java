package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.resources.language.I18n;

public class ModifierRegeneration extends Modifier {
   public ModifierRegeneration() {
      this.setFormatting(
         e -> {
            float f = e.get(PowerProperty.FACTOR) * 100.0F - 100.0F;
            return Arrays.asList(
               Language.translateToLocalFormatted(
                     "attribute.modifier." + (f < 0.0F ? "take.1" : "plus.1"), new Object[]{ItemStack.field_111284_a.format(f < 0.0F ? -f : f), ""}
                  )
                  .trim()
            );
         }
      );
   }
}
