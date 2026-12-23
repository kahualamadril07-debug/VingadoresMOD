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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.client.resources.language.I18n;

public class ModifierResistance extends Modifier {
   public ModifierResistance() {
      this.setFormatting(
         e -> {
            double d = e.get(PowerProperty.FACTOR) * 100.0F;
            String s = "(" + e.get(PowerProperty.DAMAGE_TYPE).getLocalizedName() + ")";
            return Arrays.asList(
               Language.translateToLocalFormatted(
                  "attribute.modifier." + (d < 0.0 ? "take.1" : "plus.1"), new Object[]{ItemStack.field_111284_a.format(d < 0.0 ? -d : d), s}
               )
            );
         }
      );
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      DamageType type;
      if (!source.isUnblockable() && (type = entry.get(PowerProperty.DAMAGE_TYPE)).isPresent(source)) {
         if (type == DamageType.BULLET && source instanceof DamageSourceProjectile) {
            SimulatedProjectile projectile = ((DamageSourceProjectile)source).projectile;
            if (projectile.behavior instanceof IPiercingProjectileBehavior
               && ((IPiercingProjectileBehavior)projectile.behavior).canPierceDurability(projectile, entity)) {
               return amount;
            }
         }

         if (!entity.level.isClientSide) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
         }

         return amount * (1.0F - entry.get(PowerProperty.FACTOR));
      } else {
         return amount;
      }
   }
}
