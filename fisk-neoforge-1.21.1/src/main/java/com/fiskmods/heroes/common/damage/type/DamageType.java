package com.fiskmods.heroes.common.damage.type;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;

/**
 * Port fiel de DamageType (1.7.10) para NeoForge 1.21.1: tipos de dano do mod.
 * TODAS as constantes originais preservadas (EXPLOSION, FIRE, MAGIC, CACTUS, COLD, ENERGY,
 * ELECTRICITY, SOUND, THORNS, SHURIKEN, SHARP, BLUNT, BULLET, ETERNIUM, COSMIC).
 * Predicados vanilla adaptados para DamageTypes 1.21.1.
 */
public class DamageType {
   private static final Map<String, DamageType> DEFAULT_TYPES = new HashMap<>();
   public static final DamageType EXPLOSION = new DamageType.DamageTypeVanilla("EXPLOSION", s -> s.is(DamageTypes.EXPLOSION));
   public static final DamageType FIRE = new DamageType.DamageTypeVanilla("FIRE", s -> s.is(DamageTypes.ON_FIRE) || s.is(DamageTypes.IN_FIRE) || s.is(DamageTypes.LAVA));
   public static final DamageType MAGIC = new DamageType.DamageTypeVanilla("MAGIC", s -> s.is(DamageTypes.MAGIC) || s.is(DamageTypes.INDIRECT_MAGIC));
   public static final DamageType CACTUS = new DamageType.DamageTypeVanilla("CACTUS", s -> s.is(DamageTypes.CACTUS));
   public static final DamageType COLD = new DamageType("COLD");
   public static final DamageType ENERGY = new DamageType("ENERGY");
   public static final DamageType ELECTRICITY = new DamageType("ELECTRICITY");
   public static final DamageType SOUND = new DamageType("SOUND");
   public static final DamageType THORNS = new DamageType("THORNS");
   public static final DamageType SHURIKEN = new DamageType("SHURIKEN");
   public static final DamageType SHARP = new DamageType("SHARP");
   public static final DamageType BLUNT = new DamageType("BLUNT");
   public static final DamageType BULLET = new DamageType("BULLET");
   public static final DamageType ETERNIUM = new DamageType("ETERNIUM");
   public static final DamageType COSMIC = new DamageType("COSMIC");
   public final String key;
   private final String name;

   public DamageType(String key, String name) {
      this.key = key;
      this.name = name;
   }

   public DamageType(String key) {
      this(key, "damage_type." + key.toLowerCase(Locale.ROOT) + ".name");
      DEFAULT_TYPES.put(key, this);
   }

   public String getLocalizedName() {
      return Component.translatable(this.name).getString();
   }

   public boolean isPresent(DamageSource source) {
      return source instanceof IExtendedDamage && ((IExtendedDamage)source).getExtendedDamage().contains(this);
   }

   public float get(DamageSource source) {
      return source instanceof IExtendedDamage ? ((IExtendedDamage)source).getExtendedDamage().get(this) : 0.0F;
   }

   @Override
   public int hashCode() {
      return this.key.hashCode();
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof DamageType)) {
         return false;
      }

      DamageType other = (DamageType)obj;
      return Objects.equals(this.key, other.key);
   }

   @Override
   public String toString() {
      return this.key;
   }

   public static void registerDefaults() {
      DamageTypeRegistry.INSTANCE.registry.putAll(DEFAULT_TYPES);
   }

   static {
      registerDefaults();
   }

   private static class DamageTypeVanilla extends DamageType {
      private final Predicate<DamageSource> predicate;

      public DamageTypeVanilla(String key, Predicate<DamageSource> pred) {
         super(key);
         this.predicate = pred;
      }

      @Override
      public boolean isPresent(DamageSource source) {
         return this.predicate != null && this.predicate.test(source) || super.isPresent(source);
      }

      @Override
      public float get(DamageSource source) {
         return this.predicate != null && this.predicate.test(source) ? 1.0F : super.get(source);
      }
   }
}
