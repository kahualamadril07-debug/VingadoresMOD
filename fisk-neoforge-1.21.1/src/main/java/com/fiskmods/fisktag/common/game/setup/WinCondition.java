package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.FTScoreboard;
import java.util.Comparator;

/** Port fiel de WinCondition (1.7.10) — somente os dados (nome) neste lote.
 *  NOTA (1.21.1): ScoreFunction/ScoreFormat (FTScoreboard/GamemodeKingOfTheHill) adiados com o
 *  ServerFiskTagMatch (F9h); comparator() espelha create/teamOnly do ScoreFunction original. */
public enum WinCondition {
   KILLS("kills"),
   MEMBERS("members"),
   LIVES("lives"),
   CONTROLPOINTS("controlpoints"),
   CONTROLTIME("controltime"),
   POINTS("points");

   public final String name;

   WinCondition(String name) {
      this.name = name;
   }

   public String getUnlocalizedName() {
      return "fisktag.ingame.score." + this.name;
   }

   public Comparator<FTScoreboard.Entry> comparator() {
      switch (this) {
         case KILLS:
            return FTScoreboard.COMPARING_KILLS;
         case POINTS:
            return FTScoreboard.COMPARING_SCORE;
         default:
            return (o1, o2) -> 0;
      }
   }
}
