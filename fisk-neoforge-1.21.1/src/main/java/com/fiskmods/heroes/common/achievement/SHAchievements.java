package com.fiskmods.heroes.common.achievement;

/**
 * Port fiel de SHAchievements (1.7.10): conquistas do mod.
 * Constantes originais preservadas (SUIT_FABRICATOR/SUIT_ITERATOR/COSMIC_FABRICATOR/KILL_CREETLE/
 * TIER1/TIER10/SPODERMEN); registro como advancements 1.21.1 na fase 7.
 */
public class SHAchievements {
   public static final AchievementSH SUIT_FABRICATOR = new AchievementSH("suitFabricator");
   public static final AchievementSH SUIT_ITERATOR = new AchievementSH("suitIterator");
   public static final AchievementSH COSMIC_FABRICATOR = new AchievementSH("cosmicFabricator");
   public static final AchievementSH KILL_CREETLE = new AchievementSH("killCreetle");
   public static final AchievementSH TIER1 = new AchievementSH("tier1");
   public static final AchievementSH TIER10 = new AchievementSH("tier10");
   public static final AchievementSH SPODERMEN = new AchievementSH("spodermen");
   public static final AchievementSH MOON = new AchievementSH("moon"); // fiel: conquista da Lua

   public SHAchievements() {
   }
}
