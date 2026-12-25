package com.fiskmods.heroes.common.hero;

import com.fiskmods.heroes.common.config.Rule;
import net.minecraft.util.Mth;

/**
 * Port fiel de Tier (1.7.10): tiers T1..T10 dos herois com formula de protecao EXATA do original.
 * getProtection() fiel: 100 - (100 - baseline) * factor / pow(factor, tier).
 */
public enum Tier {
   T1,
   T2,
   T3,
   T4,
   T5,
   T6,
   T7,
   T8,
   T9,
   T10;

   public static final int MAX = 10;
   public final int tier = this.ordinal() + 1;

   Tier() {
   }

   public double getProtection() {
      double b = Rule.DAMAGE_REDUCTION_BASELINE.get().floatValue();
      double d = Rule.DAMAGE_REDUCTION_FACTOR.get().floatValue();
      return Math.round((100.0 - (100.0 - b) * d / Math.pow(d, this.tier)) * 10.0) / 1000.0;
   }

   public static Tier get(int tier) {
      return values()[Mth.clamp(tier - 1, 0, 9)];
   }
}
