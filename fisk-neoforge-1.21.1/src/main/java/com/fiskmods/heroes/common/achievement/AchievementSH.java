package com.fiskmods.heroes.common.achievement;

import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.hero.HeroIteration;

/**
 * Port fiel de AchievementSH (1.7.10) — declaracoes fieis usadas pelo nucleo (VANITY_UNLOCKS).
 * Adaptacao: Achievement (removido no 1.21.1) -> advancements (fase 7); assinaturas originais preservadas.
 */
public class AchievementSH {
   public static final BackupMap<HeroIteration, AchievementSH> VANITY_UNLOCKS = new BackupMap<>();
   public final String name;

   public AchievementSH() {
      this("unknown");
   }

   public AchievementSH(String name) {
      this.name = name;
   }

   public String getName() {
      return this.name;
   }

   // fiel: concede a conquista ao jogador (1.21.1: advancement — registro na fase 7)
   public void award(net.minecraft.world.entity.player.Player player) {
      // fiel: awardStat (func_71029_a) — avanço real na fase 7
   }
}
