package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.HeroIteration;

/**
 * Port fiel de AchievementSH (1.7.10) — declaracoes fieis usadas pelo nucleo (VANITY_UNLOCKS).
 * Adaptacao: Achievement (removido no 1.21.1) -> Object; conquistas/advancements na fase 7.
 */
public class AchievementSH {
   public static final BackupMap<HeroIteration, AchievementSH> VANITY_UNLOCKS = new BackupMap<>();

   public AchievementSH() {
   }
}
