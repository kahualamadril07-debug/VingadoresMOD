package com.fiskmods.fisktag.common.game.match;

import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.ScoreTally;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.TrackedScoreTally;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageFTSession;
import com.fiskmods.fisktag.schematic.SchematicAgent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de FiskTagMatch (fisktag 1.7.10): partida em andamento (base comum cliente/servidor).
 *  NOTA (1.21.1): NBTBase vira Tag; o envio de SyncGame guarda ServerPlayer (o cast do original). */
public abstract class FiskTagMatch {
   protected final ScoreTally score = new TrackedScoreTally();
   protected final FTScoreboard scoreboard = new FTScoreboard();
   protected final EliminationMap eliminations;
   protected final FiskTagSession session;
   protected final Gamemode gamemode;
   public final List<ControlPoint> controlPoints = new ArrayList<>();
   public final List<ShieldBarrier> shields = new ArrayList<>();
   protected int timeRemaining;
   protected int redScore;
   protected int blueScore;

   protected FiskTagMatch(FiskTagSession session, Gamemode gamemode, EliminationMap eliminations, int time) {
      this.session = session;
      this.gamemode = gamemode;
      this.eliminations = eliminations;
      this.timeRemaining = time;
   }

   public abstract Tag writeToNBT(CompoundTag var1);

   public ScoreTally getScore() {
      return this.score;
   }

   public FTScoreboard getScoreboard() {
      return this.scoreboard;
   }

   public EliminationMap getEliminations() {
      return this.eliminations;
   }

   public Gamemode getGamemode() {
      return this.gamemode;
   }

   public abstract FTMap getMap();

   public int getUniqueShieldId() {
      throw new UnsupportedOperationException();
   }

   public int getTimeRemaining() {
      return this.timeRemaining;
   }

   public int getRedScore() {
      return this.redScore;
   }

   public int getBlueScore() {
      return this.blueScore;
   }

   public ControlPoint getControlPoint(int index) {
      return index >= 0 && index < this.controlPoints.size() ? this.controlPoints.get(index) : null;
   }

   public ShieldBarrier getShield(int index) {
      for (ShieldBarrier shield : this.shields) {
         if (shield.index == index) {
            return shield;
         }
      }

      return null;
   }

   public void updateCaptureTime(ScoreTeam team) {
   }

   public void updateInfo(int time, int redScore, int blueScore) {
      this.timeRemaining = time;
      this.redScore = redScore;
      this.blueScore = blueScore;
   }

   public void invalidate() {
      this.controlPoints.forEach(ControlPoint::invalidate);
   }

   public FiskTagMatch.Result update(Level world) {
      return FiskTagMatch.Result.CONTINUE;
   }

   void stop(Level world, Consumer<SchematicAgent> onFinished) {
   }

   void syncGameInfo(Player player) {
      if (player instanceof ServerPlayer serverPlayer) {
         FTNetworkManager.wrapper
            .sendTo(new MessageFTSession.SyncGame(this.gamemode, this.eliminations, this.timeRemaining, this.controlPoints, this.shields), serverPlayer);
      }
   }

   public FiskTagMatch.RespawnResult respawnPlayer(Player player, ScoreTeam team, FiskTagMatch.MatchState state) {
      return FiskTagMatch.RespawnResult.NONE;
   }

   public void resetPlayer(Player player, ScoreTeam team) {
   }

   public enum MatchState {
      START,
      END,
      UNKNOWN;
   }

   public enum RespawnResult {
      NONE,
      RESPAWN,
      SPECTATE;
   }

   public enum Result {
      CONTINUE,
      STOP;
   }
}
