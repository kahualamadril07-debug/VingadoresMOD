package com.fiskmods.heroes.common.damage.type;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Predicate;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.client.resources.language.I18n;

public class DamageType {
   private static final Map<String, DamageType> DEFAULT_TYPES = new HashMap<>();
   public static final DamageType EXPLOSION = new DamageType.DamageTypeVanilla("EXPLOSION", DamageSource::isExplosion);
   public static final DamageType FIRE = new DamageType.DamageTypeVanilla("FIRE", DamageSource::isFireDamage);
   public static final DamageType MAGIC = new DamageType.DamageTypeVanilla("MAGIC", DamageSource::isMagicDamage);
   public static final DamageType CACTUS = new DamageType.DamageTypeVanilla("CACTUS", DamageSource.cactus::equals);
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
      return Language.translateToLocal(this.name);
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
