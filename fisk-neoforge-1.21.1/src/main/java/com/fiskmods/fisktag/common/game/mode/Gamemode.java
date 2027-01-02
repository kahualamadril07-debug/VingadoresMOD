package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.SpawnLocation;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Port fiel de Gamemode (fisktag 1.7.10): registro de modos e hooks de partida.
 *  F9h: as subclasses (Elimination/TeamSwap/JohnWick/Controller/KingOfTheHill/Resurgence/
 *  Shuffle/LuckOfTheDraw/FFA/BountyHunt) e os hooks do servidor são religados fiéis. */
public class Gamemode {
   public static final Map<String, Gamemode> REGISTRY = new HashMap<>();
   private static final List<Gamemode> ID_REGISTRY = new ArrayList<>();
   public static final Gamemode DEATHMATCH = new Gamemode("deathmatch", WinCondition.KILLS);
   public static final Gamemode ELIMINATION = new GamemodeElimination("elimination", WinCondition.MEMBERS);
   public static final Gamemode TEAMSWAP = new GamemodeTeamSwap("teamswap", WinCondition.MEMBERS).setMinPlayerCount(3);
   public static final Gamemode JOHNWICK = new GamemodeJohnWick("johnwick", WinCondition.LIVES).setMinPlayerCount(3);
   public static final Gamemode CONTROLLER = new GamemodeController("controller", WinCondition.CONTROLPOINTS);
   public static final Gamemode KINGOFTHEHILL = new GamemodeKingOfTheHill("kingofthehill", WinCondition.CONTROLTIME);
   public static final Gamemode POINTS = new Gamemode("points", WinCondition.POINTS);
   public static final Gamemode RESURGENCE = new GamemodeResurgence("resurgence", WinCondition.MEMBERS).setMinPlayerCount(3);
   public static final Gamemode SHUFFLE = new GamemodeShuffle("shuffle", WinCondition.KILLS);
   public static final Gamemode LUCKOFTHEDRAW = new GamemodeLuckOfTheDraw("luckofthedraw", WinCondition.KILLS);
   public static final Gamemode FREEFORALL = new GamemodeFFA("freeforall", WinCondition.KILLS);
   public static final Gamemode BOUNTYHUNT = new GamemodeBountyHunt("bountyhunt", WinCondition.POINTS).setMinPlayerCount(4);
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

   public void onStartMatch(ServerFiskTagMatch match, BlockPos coords, FTMap map) {
   }

   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, Level world, int redScore, int blueScore) {
      return FiskTagMatch.Result.CONTINUE;
   }

   public void onUpdatePlayer(ServerFiskTagMatch match, Player player, FTPlayerData data) {
   }

   public FiskTagMatch.RespawnResult onPlayerRespawn(
      ServerFiskTagMatch match, Player player, AtomicReference<ScoreTeam> team, FiskTagMatch.MatchState state
   ) {
      return FiskTagMatch.RespawnResult.NONE;
   }

   public SpawnLocation selectSpawnLocation(ServerFiskTagMatch match, Player player, ScoreTeam team, FiskTagMatch.MatchState state) {
      return match.getMap().getRandomSpawn(team, new java.util.Random());
   }

   public Pair<HeroIteration, ItemStack> getEquipment(ServerFiskTagMatch match, Player player, ScoreTeam team, FTPlayerData data) {
      return Pair.of(data.getSuitClass().getSuit(team, data.classData.altIndex()), data.createWeapon());
   }

   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
   }

   public void onPlayerLoggedIn(FiskTagSession session, FiskTagMatch match, Player player) {
   }

   public void onPlayerLoggedOut(FiskTagSession session, FiskTagMatch match, Player player) {
   }

   public ScoreEvent.ScoreReason getKillScoreReason(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      return ScoreEvent.ScoreReason.KILL;
   }

   public ScoreEvent getScoreEvent(ScoreEvent.ScoreReason reason) {
      switch (reason) {
         case KILL:
            return ScoreEvent.KILL;
         case MELEE:
            return ScoreEvent.MELEE;
         case FRIENDLY_FIRE:
            return ScoreEvent.FRIENDLY_FIRE;
         case VICTORY:
            return ScoreEvent.VICTORY;
         default:
            return null;
      }
   }

   public int getCaptureTime(FiskTagConfig config) {
      return config.captureTicks.controller;
   }

   public static Gamemode get(int index) {
      return ID_REGISTRY.get(Mth.clamp(index, 0, REGISTRY.size() - 1));
   }

   @Nullable
   public static Gamemode get(Level world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).map(FiskTagMatch::getGamemode).orElse(null);
   }
}
