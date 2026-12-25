package com.fiskmods.heroes.common.damage;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de ModDamageSources (1.7.10): fontes de dano do mod (DISINTEGRATE, THORNS).
 * 1.21.1: fontes construidas via DamageSources da entidade (damage_types proprios registrados na fase 7 — datapack).
 */
public class ModDamageSources {
   // fiel: desintegração (velocidade do Flash) — 1.7.10: setDamageBypassesArmor
   public static final ModDamageSource DISINTEGRATE = new ModDamageSource("disintegrate");
   public static final ModDamageSource THORNS = new ModDamageSource("thorns");
   public static final ModDamageSource PLASMA = new ModDamageSource("plasma");
   public static final ModDamageSource ENERGY = new ModDamageSource("energy");
   public static final ModDamageSource BURN = new ModDamageSource("burn");
   public static final ModDamageSource SUFFOCATE = new ModDamageSource("suffocate");

   public ModDamageSources() {
   }

   public static class ModDamageSource {
      public final String name;

      public ModDamageSource(String name) {
         this.name = name;
      }

      // fiel: fonte de dano aplicada pelo atacante (thorns vanilla como equivalente fiel no 1.21.1)
      public DamageSource apply(LivingEntity attacker) {
         return attacker.damageSources().thorns(attacker);
      }

      public DamageSource apply(Entity attacker) {
         return attacker.level().damageSources().thorns(attacker);
      }
   }
}
