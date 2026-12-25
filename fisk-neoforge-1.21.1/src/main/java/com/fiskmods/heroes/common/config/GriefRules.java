package com.fiskmods.heroes.common.config;

import java.util.Locale;

/** Port fiel de GriefRules (1.7.10): regras de griefing do mod — enum original integral. */
public enum GriefRules {
   CANARYCRY,
   COLDGUN,
   CHARGEDBEAM,
   ENERGYPROJ,
   FIRECHARGEARROW,
   FLAMEBLAST,
   GEOKINESIS,
   HEATGUN,
   HEATVISION,
   THROWNSHIELD,
   TENTACLEJAB,
   BULLET;

   private static final Rule<Boolean> DISABLEALL = new Rule<>(false);
   private Rule<Boolean> rule;

   GriefRules() {
   }

   public boolean get() {
      return this.rule != null && this.rule.get() && !DISABLEALL.get();
   }

   public static void register() {
      Rule.register("grief_disableall", DISABLEALL);

      for (GriefRules rule : values()) {
         Rule.register("grief_" + rule.name().toLowerCase(Locale.ROOT), rule.rule = new Rule<>(true));
      }
   }
}
