package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;

public class ModifierWeakness extends Modifier {
   public ModifierWeakness() {
      this.setFormatting(
         e -> {
            double d = e.get(PowerProperty.FACTOR) * 100.0F - 100.0F;
            String s = "(" + e.get(PowerProperty.DAMAGE_TYPE).getLocalizedName() + ")";
            return Arrays.asList(
               StatCollector.func_74837_a(
                  "attribute.modifier." + (d < 0.0 ? "take.1" : "plus.1"), new Object[]{ItemStack.field_111284_a.format(d < 0.0 ? -d : d), s}
               )
            );
         }
      );
   }

   @Override
   public float damageTaken(
      EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (entry.get(PowerProperty.DAMAGE_TYPE).isPresent(source)) {
         if (!entity.field_70170_p.field_72995_K) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
         }

         return amount * entry.get(PowerProperty.FACTOR);
      } else {
         return amount;
      }
   }
}
