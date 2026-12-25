package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.damage.DamageSourceProjectile;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.projectile.behavior.IPiercingProjectileBehavior;
import java.util.Arrays;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de ModifierResistance (1.7.10): resistência a tipo de dano — lógica original integral. */
public class ModifierResistance extends Modifier {
   public ModifierResistance() {
      this.setFormatting(
         e -> {
            double d = e.get(PowerProperty.FACTOR) * 100.0F;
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
      DamageType type;
      if (!source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (type = entry.get(PowerProperty.DAMAGE_TYPE)).isPresent(source)) {
         if (type == DamageType.BULLET && source instanceof DamageSourceProjectile dsp) {
            SimulatedProjectile projectile = ((com.fiskmods.heroes.common.damage.DamageSourceProjectile)dsp).field_76382_s;
            if (projectile.behavior instanceof IPiercingProjectileBehavior piercing
               && piercing.canPierceDurability(projectile, entity)) {
               return amount;
            }
         }

         if (!entity.level().isClientSide()) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
         }

         return amount * (1.0F - entry.get(PowerProperty.FACTOR));
      } else {
         return amount;
      }
   }
}
