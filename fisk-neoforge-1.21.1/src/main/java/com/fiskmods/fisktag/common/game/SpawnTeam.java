package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.game.setup.ScoreTeam;

/** Port fiel de SpawnTeam (fisktag 1.7.10): time de spawn do mapa. */
public enum SpawnTeam {
   RED,
   BLUE,
   NEUTRAL;

   public static final SpawnTeam[] TEAMS = new SpawnTeam[]{RED, BLUE};

   public SpawnTeam swap() {
      return this != NEUTRAL && this != BLUE ? BLUE : RED;
   }

   public static SpawnTeam from(ScoreTeam team) {
      return team == null ? NEUTRAL : (team == ScoreTeam.RED ? RED : BLUE);
   }

   public static SpawnTeam fromOrdinal(int ordinal) {
      switch (ordinal) {
         case 0:
            return RED;
         case 1:
            return BLUE;
         default:
            return NEUTRAL;
      }
   }
}
