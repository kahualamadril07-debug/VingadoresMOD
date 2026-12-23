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
import java.util.List;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import com.fiskmods.heroes.common.compat.ChatComponentText;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.common.compat.IChatComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.level.level.Level;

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
      this.roundsRemaining = nbt.getInteger("RoundsRemaining");
      if (this.isInfinite) {
         this.score = ScoreTally.EMPTY;
      } else {
         this.score = new TrackedScoreTally();
         this.score.readFromNBT(nbt.getTagList("Score", 10));
      }
   }

   public CompoundTag writeToNBT(CompoundTag nbt) {
      nbt.setBoolean("IsInfinite", this.isInfinite);
      nbt.setInteger("RoundsRemaining", this.roundsRemaining);
      if (!this.isInfinite) {
         nbt.setTag("Score", this.score.writeToNBT());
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
      int count = world.playerEntities.size();
      int prevCount = this.prevPlayerCount;
      this.prevPlayerCount = count;
      if (count >= 1) {
         if (this.isInfinite && this.session.getMatch() == null) {
            if (count < 2) {
               this.resetCooldown(Tournament.State.CONTINUE);
               if (count != prevCount) {
                  IChatComponent curr = new ChatComponentText(String.valueOf(count));
                  IChatComponent min = new ChatComponentText(String.valueOf(2));
                  curr.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                  min.getChatStyle().setColor(EnumChatFormatting.YELLOW);
                  IChatComponent message = new ChatComponentTranslation("fisktag.ingame.tournament.waiting", new Object[]{curr, min});
                  message.getChatStyle().setColor(EnumChatFormatting.GOLD);
                  message.getChatStyle().setBold(true);
                  FTHelper.broadcastChatMessage(world, message);
               }
            } else if (prevCount < 2) {
               IChatComponent message = new ChatComponentTranslation("fisktag.ingame.tournament.starting", new Object[0]);
               message.getChatStyle().setColor(EnumChatFormatting.GOLD);
               message.getChatStyle().setBold(true);
               FTHelper.broadcastChatMessage(world, message);
            }
         }

         if (this.nextWick != null) {
            if (--this.cooldown == -80) {
               ScoreTeam team = ScoreTeam.get(this.nextWick);
               IChatComponent message = new ChatComponentTranslation("fisktag.ingame.gamemode.johnwick.info", new Object[0]);
               if (team != null) {
                  message.getChatStyle().setColor(team.formatting);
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
               this.nextGamemode = data.getRandomGamemode(world.rand, world.playerEntities.size());
               this.nextMap = data.getRandomMap(this.nextGamemode, world.rand);
               data.markDirty();
               if (this.nextMap != null && this.nextGamemode != null) {
                  FTNetworkManager.wrapper.sendToDimension(new MessageRoundStart(this.nextMap, this.nextGamemode), world.provider.dimensionId);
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
      List<Player> list = new ArrayList<>(world.playerEntities);
      FTMapData data = FTMapData.get(world);
      Gamemode gamemode = this.nextGamemode;
      FTMap map = this.nextMap;
      if (gamemode == null) {
         gamemode = data.getRandomGamemode(world.rand, list.size());
      }

      if (map == null) {
         map = data.getRandomMap(gamemode, world.rand);
      }

      if (gamemode.isTeamBased()) {
         ScoreTeam team = world.rand.nextBoolean() ? ScoreTeam.RED : ScoreTeam.BLUE;
         if (gamemode == Gamemode.JOHNWICK) {
            int i = world.rand.nextInt(list.size());
            Player wick = list.remove(i);
            list.forEach(team::join);
            team.swap().join(wick);
            if (wick instanceof ServerPlayer) {
               this.nextWick = (ServerPlayer)wick;
            }
         } else {
            while (!list.isEmpty()) {
               team.join((LivingEntity)list.remove(world.rand.nextInt(list.size())));
               team = team.swap();
            }
         }
      }

      int time = Mth.ceiling_float_int(20 * data.config().map(t -> t.roundLength).orElse(300) * map.getRoundLength());
      this.session.startGame(world, map, gamemode, time);
   }

   public void printScore(Level world) {
      if (!this.isInfinite) {
         List<Player> list = new ArrayList<>(world.playerEntities);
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

            IChatComponent points = new ChatComponentText(p);
            IChatComponent line = new ChatComponentText(s);
            IChatComponent name = new ChatComponentText(player.getCommandSenderName());
            IChatComponent c = new ChatComponentTranslation("#%s - %s%s - %s", new Object[]{i + 1, line, points, name});
            points.getChatStyle().setColor(EnumChatFormatting.YELLOW);
            line.getChatStyle().setColor(EnumChatFormatting.DARK_GRAY);
            name.getChatStyle().setColor(EnumChatFormatting.GREEN);
            c.getChatStyle()
               .setColor(i == 0 ? EnumChatFormatting.GOLD : (i == 1 ? EnumChatFormatting.GRAY : EnumChatFormatting.DARK_GREEN))
               .setBold(i == 0);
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

      ShutdownState() {
      }
   }

   public enum State {
      START,
      CONTINUE;

      State() {
      }
   }
}
