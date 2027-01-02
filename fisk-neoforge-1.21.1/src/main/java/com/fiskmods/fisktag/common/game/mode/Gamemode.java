package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** Port fiel de Gamemode (1.7.10) — somente o registro e os dados neste lote.
 *  NOTA (1.21.1): as subclasses (GamemodeElimination/TeamSwap/JohnWick/Controller/KingOfTheHill/
 *  Resurgence/Shuffle/LuckOfTheDraw/FFA/BountyHunt) e os hooks de partida (FiskTagMatch/Session)
 *  ficam adiados com o engine de partida; as constantes usam a classe base por enquanto. */
public class Gamemode {
   public static final Map<String, Gamemode> REGISTRY = new HashMap<>();
   private static final List<Gamemode> ID_REGISTRY = new ArrayList<>();
   public static final Gamemode DEATHMATCH = new Gamemode("deathmatch", WinCondition.KILLS);
   public static final Gamemode ELIMINATION = new Gamemode("elimination", WinCondition.MEMBERS);
   public static final Gamemode TEAMSWAP = new Gamemode("teamswap", WinCondition.MEMBERS).setMinPlayerCount(3);
   public static final Gamemode JOHNWICK = new Gamemode("johnwick", WinCondition.LIVES).setMinPlayerCount(3);
   public static final Gamemode CONTROLLER = new Gamemode("controller", WinCondition.CONTROLPOINTS);
   public static final Gamemode KINGOFTHEHILL = new Gamemode("kingofthehill", WinCondition.CONTROLTIME);
   public static final Gamemode POINTS = new Gamemode("points", WinCondition.POINTS);
   public static final Gamemode RESURGENCE = new Gamemode("resurgence", WinCondition.MEMBERS).setMinPlayerCount(3);
   public static final Gamemode SHUFFLE = new Gamemode("shuffle", WinCondition.KILLS);
   public static final Gamemode LUCKOFTHEDRAW = new Gamemode("luckofthedraw", WinCondition.KILLS);
   public static final Gamemode FREEFORALL = new Gamemode("freeforall", WinCondition.KILLS);
   public static final Gamemode BOUNTYHUNT = new Gamemode("bountyhunt", WinCondition.POINTS).setMinPlayerCount(4);
   public final String name;
   public final WinCondition winCondition;
   public final int id;
   private int minPlayerCount;

   public Gamemode(String name, WinCondition winCondition) {
      this.name = name;
      this.winCondition = winCondition;
      this.id = ID_REGISTRY.size();
      ID_REGISTRY.add(this);
      REGISTRY.put(name, this);
   }

   public Gamemode setMinPlayerCount(int minPlayers) {
      this.minPlayerCount = minPlayers;
      return this;
   }

   public int getMinPlayerCount() {
      return this.minPlayerCount;
   }

   public String getUnlocalizedName() {
      return "fisktag.ingame.gamemode." + this.name;
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public boolean isTeamBased() {
      return true;
   }

   public int getCaptureTime(FiskTagConfig config) {
      return config.captureTicks.controller;
   }

   public ScoreEvent getScoreEvent(ScoreEvent.ScoreReason reason) {
      switch (reason) {
         case KILL:
            return ScoreEvent.KILL;
         case MELEE:
            return ScoreEvent.MELEE_KILL;
         case FRIENDLY_FIRE:
            return ScoreEvent.FRIENDLY_FIRE;
         case VICTORY:
            return ScoreEvent.VICTORY;
         default:
            return null;
      }
   }

   public static Gamemode get(int index) {
      return ID_REGISTRY.get(Mth.clamp(index, 0, REGISTRY.size() - 1));
   }
}
