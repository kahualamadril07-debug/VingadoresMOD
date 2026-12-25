package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierWeakness (1.7.10): fraqueza por tipo de dano — lógica original integral. */
public class ModifierWeakness extends Modifier {
   public ModifierWeakness() {
      this.setFormatting(
         e -> {
            double d = e.get(PowerProperty.FACTOR) * 100.0F - 100.0F;
            String s = "(" + e.get(PowerProperty.DAMAGE_TYPE).getLocalizedName() + ")";
            return Arrays.asList(
               Component.translatable(
                  "attribute.modifier." + (d < 0.0 ? "take.1" : "plus.1"),
                  String.format("%.1f", d < 0.0 ? -d : d), s
               ).getString()
            );
         }
      );
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (entry.get(PowerProperty.DAMAGE_TYPE).isPresent(source)) {
         if (!entity.level().isClientSide()) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
         }

         return amount * entry.get(PowerProperty.FACTOR);
      } else {
         return amount;
      }
   }
}
