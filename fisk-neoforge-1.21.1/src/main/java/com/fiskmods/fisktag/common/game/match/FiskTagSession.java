package com.fiskmods.fisktag.common.game.match;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageFTSession;
import com.fiskmods.fisktag.common.network.MessageSyncExperience;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.fisktag.util.ScoreboardHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Port fiel de FiskTagSession (fisktag 1.7.10): sessão de partida/torneio do mundo.
 *
 * <p>NOTA (1.21.1): a criação/leitura da partida de servidor (ServerFiskTagMatch.start/readFromNBT)
 * fica adiada para o lote do servidor (F9h) — startGame apenas limpa a referência e o bloco
 * "Match" do NBT é ignorado na leitura. markDirty (func_76185_a) não existe no molde do FTMapData
 * do port (WeakHashMap) e é omitido.</p>
 */
public class FiskTagSession {
   private Tournament tournament;
   private FiskTagMatch match;
   private FTScoreboard postMatchScoreboard;

   private FiskTagSession() {
   }

   public FiskTagSession(FTMapData data, CompoundTag nbt) {
      if (nbt.contains("Tournament", Tag.TAG_COMPOUND)) {
         this.tournament = new Tournament(this, nbt.getCompound("Tournament"));
      }

      // NOTA (1.21.1): bloco "Match" (ServerFiskTagMatch.readFromNBT) adiado com o lote do servidor (F9h)
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      if (this.tournament != null) {
         nbt.put("Tournament", this.tournament.writeToNBT(new CompoundTag()));
      }

      if (this.match != null) {
         Tag tag = this.match.writeToNBT(new CompoundTag());
         if (tag != null) {
            nbt.put("Match", tag);
         }
      }

      return nbt;
   }

   public Tournament getTournament() {
      return this.tournament;
   }

   public FiskTagMatch getMatch() {
      return this.match;
   }

   public FTScoreboard getScoreboard() {
      return this.match != null ? this.match.getScoreboard() : this.postMatchScoreboard;
   }

   public boolean isActive() {
      return this.match != null || this.tournament != null;
   }

   public void update(Level world) {
      if (this.tournament != null) {
         this.tournament.update(world);
      }

      if (this.match != null && this.match.update(world) == FiskTagMatch.Result.STOP) {
         this.stopGame(world);
      }
   }

   private int calculateXp(Player player) {
      return this.match.score.get(player);
   }

   void respawn(Player player, ScoreTeam team, FiskTagMatch.MatchState state) {
      FTPlayerData data = FTPlayerData.getData(player);
      if (this.match != null) {
         this.match.syncGameInfo(player);
         if (state == FiskTagMatch.MatchState.END) {
            int xp;
            if (team != null && (xp = this.calculateXp(player)) != 0) {
               data.getExperience().add(xp);
               if (player instanceof ServerPlayer serverPlayer) {
                  FTNetworkManager.wrapper.sendTo(new MessageSyncExperience(player, data.getExperience()), serverPlayer);
               }
            }

            FiskTagConfig.dispatchSound(player, SoundTrigger.MATCH_END);
         } else if (this.match.respawnPlayer(player, team, state) == FiskTagMatch.RespawnResult.RESPAWN) {
            data.setState(FTPlayerData.PlayerState.PLAYING);
            return;
         }
      } else {
         if (player instanceof ServerPlayer serverPlayer) {
            FTNetworkManager.wrapper.sendTo(new MessageFTSession.StopGame(), serverPlayer);
         }
      }

      FTHelper.prepareRespawn(player);
      ScoreboardHelper.removeFromTeams(player);
      if (state != FiskTagMatch.MatchState.END && this.match != null && this.match.getMap() != null) {
         FTHelper.setPlayerOnMap(player, this.match.getMap());
         data.setState(FTPlayerData.PlayerState.SPECTATING);
      } else {
         FTHelper.setPlayerInLobby(player);
         data.setState(FTPlayerData.PlayerState.INACTIVE);
      }
   }

   public void respawn(Player player, FiskTagMatch.MatchState state) {
      this.respawn(player, ScoreTeam.get(player), state);
   }

   void startGame(Level world, FTMap map, Gamemode gamemode, int time) {
      if (this.tournament != null) {
         this.tournament.decrementRounds();
      }

      // NOTA (1.21.1): ServerFiskTagMatch.start adiado com o lote do servidor (F9h) — ver javadoc da classe
      this.setMatchInfo(null);
   }

   public void stopGame(Level world) {
      if (this.match != null) {
         if (this.tournament != null) {
            this.tournament.setShutdownState(Tournament.ShutdownState.SHUTTING_DOWN);
         }

         this.postMatchScoreboard = this.match.getScoreboard();
         this.match.stop(world, agent -> {
            if (this.tournament != null) {
               this.tournament.setShutdownState(Tournament.ShutdownState.SHUTDOWN_COMPLETE);
               this.tournament.resetCooldown(Tournament.State.CONTINUE);
            }
         });
         this.setMatchInfo(null);
         if (this.tournament != null && this.tournament.getRoundsRemaining() == 0) {
            this.stopTournament(world);
         }
      }
   }

   private void startTournament(Level world, Tournament.Info info) {
      this.tournament = info.create(this);
      this.tournament.resetCooldown(Tournament.State.START);
   }

   public void stopTournament(Level world) {
      this.stopGame(world);
      this.tournament.printScore(world);
      this.tournament = null;
   }

   public void increaseScore(Entity entity, int amount) {
      if (this.tournament != null) {
         this.tournament.getScore().add(entity, amount);
      }

      if (this.match != null) {
         this.match.getScore().add(entity, amount);
      }
   }

   public void setMatchInfo(FiskTagMatch match) {
      if (this.match != null && match == null) {
         this.match.invalidate();
      }

      this.match = match;
   }

   public static Optional<FiskTagSession> get(Level world) {
      return Optional.ofNullable(FTMapData.get(world).getActiveSession());
   }

   public static FiskTagSession empty() {
      return new FiskTagSession();
   }

   public static void start(Level world, Tournament.Info info) {
      FiskTagSession session = new FiskTagSession();
      session.startTournament(world, info);
      FTMapData.get(world).setSession(session);
   }

   public static void start(Level world, FTMap map, Gamemode gamemode, int time) {
      FiskTagSession session = new FiskTagSession();
      session.startGame(world, map, gamemode, time);
      FTMapData.get(world).setSession(session);
   }
}
