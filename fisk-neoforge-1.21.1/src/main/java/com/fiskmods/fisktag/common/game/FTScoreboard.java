package com.fiskmods.fisktag.common.game;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.game.setup.FTScoreObjective;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.heroes.util.SHFormatHelper;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de FTScoreboard (fisktag 1.7.10): entradas de placar pós/pós-partida (kills/deaths/score/level).
 *  NOTA (1.21.1): ByteBufUtils do Forge vira SaveHelper; a lista de jogadores é Level.players(). */
public class FTScoreboard {
   public static final Comparator<FTScoreboard.Entry> COMPARING_SCORE = Comparator.comparing(FTScoreboard.Entry::getScore);
   public static final Comparator<FTScoreboard.Entry> COMPARING_KILLS = Comparator.comparing(FTScoreboard.Entry::getKills);
   public static final Comparator<FTScoreboard.Entry> COMPARING_DEATHS = Comparator.comparing(FTScoreboard.Entry::getDeaths);
   public static final Comparator<FTScoreboard.Entry> COMPARING_ELIMINATED = Comparator.comparing(FTScoreboard.Entry::isEliminated);
   private final Map<String, FTScoreboard.Entry> entries = new HashMap<>();
   private Gamemode gamemode = Gamemode.DEATHMATCH;

   public FTScoreboard() {
   }

   public FTScoreboard(ByteBuf buf) {
      this.gamemode = Gamemode.get(buf.readUnsignedByte());
      int l = buf.readUnsignedByte();

      for (int i = 0; i < l; i++) {
         FTScoreboard.Entry e = new FTScoreboard.Entry(buf);
         this.entries.put(e.name, e);
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.gamemode.id);
      buf.writeByte(this.entries.size());
      this.entries.values().forEach(t -> t.toBytes(buf));
   }

   public void update(Level world) {
      FiskTagMatch match = FiskTagSession.get(world).map(FiskTagSession::getMatch).orElse(null);
      if (match != null) {
         this.gamemode = match.getGamemode();
         this.entries.values().forEach(FTScoreboard.Entry::eliminate);
         if (!this.gamemode.isTeamBased()) {
            for (Player player : world.players()) {
               if (FTPlayerData.PlayerState.get(player).isPlaying()) {
                  this.updatePlayer(player, match, null);
               }
            }
         } else {
            for (ScoreTeam team : ScoreTeam.values()) {
               team.getMembers2(world).forEach(t -> this.updatePlayer(t, match, team));
            }
         }
      } else {
         this.entries.clear();
         this.gamemode = Gamemode.DEATHMATCH;
      }
   }

   private void updatePlayer(Player player, FiskTagMatch match, ScoreTeam team) {
      String name = player.getName().getString();
      FTScoreboard.Entry e = this.entries.get(name);
      int kills = FTScoreObjective.KILLS.points(player);
      int deaths = FTScoreObjective.DEATHS.points(player);
      int score = match.getScore().get(player);
      int level = FTPlayerData.getData(player).getExperience().getLevel();
      if (e == null) {
         this.entries.put(name, new FTScoreboard.Entry(team, name, kills, deaths, score, level));
      } else {
         e.update(team, kills, deaths, score, level);
      }
   }

   public Collection<FTScoreboard.Entry> getEntries() {
      return this.entries.values();
   }

   public Gamemode getGamemode() {
      return this.gamemode;
   }

   public Comparator<FTScoreboard.Entry> comparator() {
      return COMPARING_ELIMINATED.thenComparing(this.gamemode.winCondition.comparator().reversed())
         .thenComparing(COMPARING_SCORE.reversed())
         .thenComparing(COMPARING_KILLS.reversed())
         .thenComparing(COMPARING_DEATHS);
   }

   public static class Entry {
      public final String name;
      private ScoreTeam team;
      private int kills;
      private int deaths;
      private int score;
      private int level;
      private boolean isEliminated;

      public Entry(ScoreTeam team, String name, int kills, int deaths, int score, int level) {
         this.team = team;
         this.name = name;
         this.kills = kills;
         this.deaths = deaths;
         this.score = score;
         this.level = level;
      }

      public Entry(ByteBuf buf) {
         this.team = ScoreTeam.fromBias(buf.readByte());
         this.name = SaveHelper.readUTF8String(buf);
         this.kills = buf.readShort();
         this.deaths = buf.readShort();
         this.score = buf.readInt();
         this.level = buf.readUnsignedByte();
         this.isEliminated = buf.readBoolean();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeByte(this.team != null ? this.team.getBias() : 0);
         SaveHelper.writeUTF8String(buf, this.name);
         buf.writeShort(this.kills);
         buf.writeShort(this.deaths);
         buf.writeInt(this.score);
         buf.writeByte(this.level);
         buf.writeBoolean(this.isEliminated);
      }

      public void eliminate() {
         this.isEliminated = true;
      }

      public void update(ScoreTeam team, int kills, int deaths, int score, int level) {
         this.team = team;
         this.kills = kills;
         this.deaths = deaths;
         this.score = score;
         this.level = level;
         this.isEliminated = false;
      }

      public ScoreTeam getTeam() {
         return this.team;
      }

      public int getKills() {
         return this.kills;
      }

      public int getDeaths() {
         return this.deaths;
      }

      public int getScore() {
         return this.score;
      }

      public int getLevel() {
         return this.level;
      }

      public boolean isEliminated() {
         return this.isEliminated;
      }

      public String format(int index) {
         switch (index) {
            case 0:
               return this.name;
            case 1:
               return SHFormatHelper.formatNumber(this.score);
            case 2:
               return SHFormatHelper.formatNumber(this.kills);
            case 3:
               return SHFormatHelper.formatNumber(this.deaths);
            default:
               return "N/A";
         }
      }
   }
}
