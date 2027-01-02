package com.fiskmods.fisktag.common.game.match;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.ScoreTally;
import com.fiskmods.fisktag.common.game.TrackedScoreTally;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageOverlayMessage;
import com.fiskmods.fisktag.common.network.MessageRoundStart;
import com.fiskmods.fisktag.util.FTHelper;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import java.util.ArrayList;
import java.util.Random;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de Tournament (fisktag 1.7.10): torneio por rodadas sobre a sessão.
 *  NOTA (1.21.1): componentes viram Component (literais/translatable) com withStyle; os sorteios
 *  de mapa/modo usam um java.util.Random proprio onde o original usava world.rand. */
public class Tournament {
   public static final int MIN_PLAYERS = 2;
   private final FiskTagSession session;
   private final ScoreTally score;
   private final boolean isInfinite;
   private Tournament.ShutdownState shutdownState = Tournament.ShutdownState.UNKNOWN;
   private int roundsRemaining;
   private int cooldown;
   private FTMap nextMap;
   private Gamemode nextGamemode;
   private ServerPlayer nextWick;
   private final Random rand = new Random();
   private int prevPlayerCount;

   private Tournament(FiskTagSession session, ScoreTally score, boolean isInfinite, int rounds) {
      this.session = session;
      this.score = score;
      this.isInfinite = isInfinite;
      this.roundsRemaining = rounds;
   }

   public Tournament(FiskTagSession session, CompoundTag nbt) {
      this.session = session;
      this.isInfinite = nbt.getBoolean("IsInfinite");
      this.roundsRemaining = nbt.getInt("RoundsRemaining");
      if (this.isInfinite) {
         this.score = ScoreTally.EMPTY;
      } else {
         this.score = new TrackedScoreTally();
         this.score.readFromNBT(nbt.getList("Score", Tag.TAG_COMPOUND));
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.putBoolean("IsInfinite", this.isInfinite);
      nbt.putInt("RoundsRemaining", this.roundsRemaining);
      if (!this.isInfinite) {
         nbt.put("Score", this.score.writeToNBT());
      }

      return nbt;
   }

   public ScoreTally getScore() {
      return this.score;
   }

   public boolean isInfinite() {
      return this.isInfinite;
   }

   public int getRoundsRemaining() {
      return this.roundsRemaining;
   }

   public void decrementRounds() {
      if (!this.isInfinite) {
         this.roundsRemaining--;
      }
   }

   public void resetCooldown(Tournament.State state) {
      if (state == Tournament.State.START) {
         this.cooldown = 120;
      } else if (this.roundsRemaining > 0) {
         this.cooldown = 260;
      }
   }

   public int getCooldown() {
      return this.cooldown;
   }

   public FTMap getNextMap() {
      return this.nextMap;
   }

   public Gamemode getNextGamemode() {
      return this.nextGamemode;
   }

   public void setShutdownState(Tournament.ShutdownState shutdownState) {
      this.shutdownState = shutdownState;
   }

   public void update(Level world) {
      int count = world.players().size();
      int prevCount = this.prevPlayerCount;
      this.prevPlayerCount = count;
      if (count >= 1) {
         if (this.isInfinite && this.session.getMatch() == null) {
            if (count < 2) {
               this.resetCooldown(Tournament.State.CONTINUE);
               if (count != prevCount) {
                  MutableComponent curr = Component.literal(String.valueOf(count));
                  MutableComponent min = Component.literal(String.valueOf(2));
                  curr.withStyle(ChatFormatting.YELLOW);
                  min.withStyle(ChatFormatting.YELLOW);
                  MutableComponent message = Component.translatable("fisktag.ingame.tournament.waiting", curr, min);
                  message.withStyle(ChatFormatting.GOLD);
                  message.withStyle(ChatFormatting.BOLD);
                  FTHelper.broadcastChatMessage(world, message);
               }
            } else if (prevCount < 2) {
               MutableComponent message = Component.translatable("fisktag.ingame.tournament.starting");
               message.withStyle(ChatFormatting.GOLD);
               message.withStyle(ChatFormatting.BOLD);
               FTHelper.broadcastChatMessage(world, message);
            }
         }

         if (this.nextWick != null) {
            if (--this.cooldown == -80) {
               ScoreTeam team = ScoreTeam.get(this.nextWick);
               MutableComponent message = Component.translatable("fisktag.ingame.gamemode.johnwick.info");
               if (team != null) {
                  message.withStyle(team.formatting);
               }

               FTNetworkManager.wrapper.sendTo(new MessageOverlayMessage(0, message, 100), this.nextWick);
               FiskTagConfig.dispatchSound(this.nextWick, SoundTrigger.JOHN_WICK);
               this.nextWick = null;
            }
         } else if (this.cooldown <= 0) {
            if (this.shutdownState != Tournament.ShutdownState.SHUTTING_DOWN && this.session.getMatch() == null) {
               this.resetCooldown(Tournament.State.START);
            }
         } else {
            if (this.cooldown == 120) {
               FTMapData data = FTMapData.get(world);
               this.nextGamemode = data.getRandomGamemode(this.rand, world.players().size());
               this.nextMap = data.getRandomMap(this.nextGamemode, this.rand);
               if (this.nextMap != null && this.nextGamemode != null) {
                  FTNetworkManager.wrapper.sendToDimension(new MessageRoundStart(this.nextMap, this.nextGamemode), world.dimension());
               } else {
                  this.cooldown = 140;
               }
            }

            if (--this.cooldown == 0) {
               this.continueTournament(world);
            }
         }
      }
   }

   public void continueTournament(Level world) {
      List<Player> list = new ArrayList<>(world.players());
      FTMapData data = FTMapData.get(world);
      Gamemode gamemode = this.nextGamemode;
      FTMap map = this.nextMap;
      if (gamemode == null) {
         gamemode = data.getRandomGamemode(this.rand, list.size());
      }

      if (map == null) {
         map = data.getRandomMap(gamemode, this.rand);
      }

      if (gamemode.isTeamBased()) {
         ScoreTeam team = world.random.nextBoolean() ? ScoreTeam.RED : ScoreTeam.BLUE;
         if (gamemode == Gamemode.JOHNWICK) {
            int i = world.random.nextInt(list.size());
            Player wick = list.remove(i);
            list.forEach(team::join);
            team.swap().join(wick);
            if (wick instanceof ServerPlayer serverPlayer) {
               this.nextWick = serverPlayer;
            }
         } else {
            while (!list.isEmpty()) {
               team.join((LivingEntity)list.remove(world.random.nextInt(list.size())));
               team = team.swap();
            }
         }
      }

      int time = Mth.floor(20 * data.config().map(t -> t.roundLength).orElse(300) * map.getRoundLength());
      this.session.startGame(world, map, gamemode, time);
   }

   public void printScore(Level world) {
      if (!this.isInfinite) {
         List<Player> list = new ArrayList<>(world.players());
         list.sort(this.score.comparator().reversed());
         int maxLength = 0;

         for (Player player : list) {
            maxLength = Math.max(String.valueOf(this.score.get(player)).length(), maxLength);
         }

         for (int i = list.size() - 1; i >= 0; i--) {
            Player player = list.get(i);
            String p = String.valueOf(this.score.get(player));
            String s = "";

            for (int j = 0; j < maxLength - p.length(); j++) {
               s = s + "_";
            }

            MutableComponent points = Component.literal(p);
            MutableComponent line = Component.literal(s);
            MutableComponent name = Component.literal(player.getName().getString());
            MutableComponent c = Component.translatable("#%s - %s%s - %s", i + 1, line, points, name);
            points.withStyle(ChatFormatting.YELLOW);
            line.withStyle(ChatFormatting.DARK_GRAY);
            name.withStyle(ChatFormatting.GREEN);
            c.withStyle(i == 0 ? ChatFormatting.GOLD : (i == 1 ? ChatFormatting.GRAY : ChatFormatting.DARK_GREEN));
            c.withStyle(ChatFormatting.BOLD);
            FTHelper.broadcastChatMessage(world, c);
         }
      }
   }

   public static Tournament.Info bounded(int rounds) {
      return new Tournament.Info(false, rounds);
   }

   public static Tournament.Info infinite() {
      return new Tournament.Info(true, 1);
   }

   public static class Info {
      public final boolean isInfinite;
      public final int maxRounds;

      private Info(boolean isInfinite, int maxRounds) {
         this.isInfinite = isInfinite;
         this.maxRounds = maxRounds;
      }

      public Tournament create(FiskTagSession session) {
         return new Tournament(session, this.isInfinite ? ScoreTally.EMPTY : new TrackedScoreTally(), this.isInfinite, this.maxRounds);
      }
   }

   public enum ShutdownState {
      UNKNOWN,
      SHUTTING_DOWN,
      SHUTDOWN_COMPLETE;
   }

   public enum State {
      START,
      CONTINUE;
   }
}
