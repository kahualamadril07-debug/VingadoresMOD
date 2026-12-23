package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import javax.annotation.Nonnull;

public enum SpawnTeam {
   RED,
   BLUE,
   NEUTRAL;

   public static final SpawnTeam[] TEAMS = new SpawnTeam[]{RED, BLUE};

   SpawnTeam() {
   }

   public SpawnTeam swap() {
      return this != NEUTRAL && this != BLUE ? BLUE : RED;
   }

   @Nonnull
   public static SpawnTeam from(ScoreTeam team) {
      return team == null ? NEUTRAL : (team == ScoreTeam.RED ? RED : BLUE);
   }

   @Nonnull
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
