package com.fiskmods.fisktag.common.game.setup;

/** Port fiel de WinCondition (1.7.10) — somente os dados (nome) neste lote.
 *  NOTA (1.21.1): ScoreFunction/ScoreFormat (FTScoreboard/GamemodeKingOfTheHill) adiados com o engine de partida. */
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
}
