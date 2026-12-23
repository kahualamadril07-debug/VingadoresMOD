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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.StatCollector;

public class ModifierResistance extends Modifier {
   public ModifierResistance() {
      this.setFormatting(
         e -> {
            double d = e.get(PowerProperty.FACTOR) * 100.0F;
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
      DamageType type;
      if (!source.func_76363_c() && (type = entry.get(PowerProperty.DAMAGE_TYPE)).isPresent(source)) {
         if (type == DamageType.BULLET && source instanceof DamageSourceProjectile) {
            SimulatedProjectile projectile = ((DamageSourceProjectile)source).field_76382_s;
            if (projectile.behavior instanceof IPiercingProjectileBehavior
               && ((IPiercingProjectileBehavior)projectile.behavior).canPierceDurability(projectile, entity)) {
               return amount;
            }
         }

         if (!entity.field_70170_p.field_72995_K) {
            entry.dispatchSoundAtEntity(entity, SoundTrigger.APPLY);
         }

         return amount * (1.0F - entry.get(PowerProperty.FACTOR));
      } else {
         return amount;
      }
   }
}
