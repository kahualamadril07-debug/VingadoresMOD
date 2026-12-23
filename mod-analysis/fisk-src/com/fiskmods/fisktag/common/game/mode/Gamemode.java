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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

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

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return I18n.func_135052_a(this.getUnlocalizedName(), new Object[0]);
   }

   public boolean isTeamBased() {
      return true;
   }

   public void onStartMatch(ServerFiskTagMatch match, ChunkCoordinates coords, FTMap map) {
   }

   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, World world, int redScore, int blueScore) {
      return FiskTagMatch.Result.CONTINUE;
   }

   public void onUpdatePlayer(ServerFiskTagMatch match, EntityPlayer player, FTPlayerData data) {
   }

   public FiskTagMatch.RespawnResult onPlayerRespawn(
      ServerFiskTagMatch match, EntityPlayer player, AtomicReference<ScoreTeam> team, FiskTagMatch.MatchState state
   ) {
      return FiskTagMatch.RespawnResult.NONE;
   }

   public SpawnLocation selectSpawnLocation(ServerFiskTagMatch match, EntityPlayer player, ScoreTeam team, FiskTagMatch.MatchState state) {
      return match.getMap().getRandomSpawn(team, player.func_70681_au());
   }

   public Pair<HeroIteration, ItemStack> getEquipment(ServerFiskTagMatch match, EntityPlayer player, ScoreTeam team, FTPlayerData data) {
      return Pair.of(data.getSuitClass().getSuit(team, data.classData.altIndex()), data.createWeapon());
   }

   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, EntityPlayer player, EntityLivingBase attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
   }

   public void onPlayerLoggedIn(FiskTagSession session, FiskTagMatch match, EntityPlayer player) {
   }

   public void onPlayerLoggedOut(FiskTagSession session, FiskTagMatch match, EntityPlayer player) {
   }

   public ScoreEvent.ScoreReason getKillScoreReason(
      FiskTagSession session, FiskTagMatch match, EntityPlayer player, EntityLivingBase attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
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
      return ID_REGISTRY.get(MathHelper.func_76125_a(index, 0, REGISTRY.size() - 1));
   }

   public static Gamemode get(World world) {
      return FiskTagSession.get(world).map(FiskTagSession::getMatch).map(FiskTagMatch::getGamemode).orElse(null);
   }
}
