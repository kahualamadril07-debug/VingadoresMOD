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
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class FiskTagSession {
   private Tournament tournament;
   private FiskTagMatch match;
   private FTScoreboard postMatchScoreboard;

   private FiskTagSession() {
   }

   public FiskTagSession(FTMapData data, NBTTagCompound nbt) {
      if (nbt.func_150297_b("Tournament", 10)) {
         this.tournament = new Tournament(this, nbt.func_74775_l("Tournament"));
      }

      if (nbt.func_150297_b("Match", 10)) {
         this.match = ServerFiskTagMatch.readFromNBT(this, data, nbt.func_74775_l("Match"));
      }
   }

   public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
      if (this.tournament != null) {
         nbt.func_74782_a("Tournament", this.tournament.writeToNBT(new NBTTagCompound()));
      }

      if (this.match != null) {
         NBTBase tag = this.match.writeToNBT(new NBTTagCompound());
         if (tag != null) {
            nbt.func_74782_a("Match", tag);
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

   public void update(World world) {
      if (this.tournament != null) {
         this.tournament.update(world);
      }

      if (this.match != null && this.match.update(world) == FiskTagMatch.Result.STOP) {
         this.stopGame(world);
      }
   }

   private int calculateXp(EntityPlayer player) {
      return this.match.score.get(player);
   }

   void respawn(EntityPlayer player, ScoreTeam team, FiskTagMatch.MatchState state) {
      FTPlayerData data = FTPlayerData.getData(player);
      if (this.match != null) {
         this.match.syncGameInfo(player);
         if (state == FiskTagMatch.MatchState.END) {
            int xp;
            if (team != null && (xp = this.calculateXp(player)) != 0) {
               data.getExperience().add(xp);
               FTNetworkManager.wrapper.sendTo(new MessageSyncExperience(player, data.getExperience()), (EntityPlayerMP)player);
            }

            FiskTagConfig.dispatchSound(player, SoundTrigger.MATCH_END);
         } else if (this.match.respawnPlayer(player, team, state) == FiskTagMatch.RespawnResult.RESPAWN) {
            data.setState(FTPlayerData.PlayerState.PLAYING);
            return;
         }
      } else {
         FTNetworkManager.wrapper.sendTo(new MessageFTSession.StopGame(), (EntityPlayerMP)player);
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

   public void respawn(EntityPlayer player, FiskTagMatch.MatchState state) {
      this.respawn(player, ScoreTeam.get(player), state);
   }

   void startGame(World world, FTMap map, Gamemode gamemode, int time) {
      if (this.tournament != null) {
         this.tournament.decrementRounds();
      }

      this.setMatchInfo(ServerFiskTagMatch.start(this, world, map, gamemode, time));
      FTMapData.get(world).func_76185_a();
   }

   public void stopGame(World world) {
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
         FTMapData.get(world).func_76185_a();
         if (this.tournament != null && this.tournament.getRoundsRemaining() == 0) {
            this.stopTournament(world);
         }
      }
   }

   private void startTournament(World world, Tournament.Info info) {
      this.tournament = info.create(this);
      this.tournament.resetCooldown(Tournament.State.START);
      FTMapData.get(world).func_76185_a();
   }

   public void stopTournament(World world) {
      this.stopGame(world);
      this.tournament.printScore(world);
      this.tournament = null;
      FTMapData.get(world).func_76185_a();
   }

   public void increaseScore(Entity entity, int amount) {
      if (this.tournament != null) {
         this.tournament.getScore().add(entity, amount);
      }

      if (this.match != null) {
         this.match.getScore().add(entity, amount);
      }

      FTMapData.get(entity.field_70170_p).func_76185_a();
   }

   public void setMatchInfo(FiskTagMatch match) {
      if (this.match != null && match == null) {
         this.match.invalidate();
      }

      this.match = match;
   }

   public static Optional<FiskTagSession> get(World world) {
      return Optional.ofNullable(FTMapData.get(world).getActiveSession());
   }

   public static FiskTagSession empty() {
      return new FiskTagSession();
   }

   public static void start(World world, Tournament.Info info) {
      FiskTagSession session = new FiskTagSession();
      session.startTournament(world, info);
      FTMapData.get(world).setSession(session);
   }

   public static void start(World world, FTMap map, Gamemode gamemode, int time) {
      FiskTagSession session = new FiskTagSession();
      session.startGame(world, map, gamemode, time);
      FTMapData.get(world).setSession(session);
   }
}
