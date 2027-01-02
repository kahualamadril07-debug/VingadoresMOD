package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.game.CaptureState;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Port fiel de ScoreTeam (1.7.10): ScorePlayerTeam vira PlayerTeam.
 *  F9h: estaticas KILLS/DEATHS/POINTS e getSize/getLivesLeft/getPointsControlled/getControlTime
 *  religados fieis com o ServerFiskTagMatch. */
public enum ScoreTeam {
   RED(ChatFormatting.RED),
   BLUE(ChatFormatting.BLUE);

   public final ChatFormatting formatting;
   public final String key = "fisktag_" + this.name();

   public static final ToIntFunction<Player> KILLS = FTScoreObjective.KILLS::points;
   public static final ToIntFunction<Player> DEATHS = FTScoreObjective.DEATHS::points;
   public static final ToIntBiFunction<Player, ServerFiskTagMatch> POINTS = (t, u) -> u.getScore().get(t);

   ScoreTeam(ChatFormatting formatting) {
      this.formatting = formatting;
   }

   public String getUnlocalizedName() {
      return "fisktag.team." + this.name().toLowerCase(Locale.ROOT);
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public PlayerTeam get(Level world) {
      return world.getScoreboard().getPlayerTeam(this.key);
   }

   public Optional<FTTeam> getTeam(Level world) {
      return FTMapData.get(world).config().map(t -> t.getTeam(this));
   }

   public FTTeam fromConfig(FiskTagConfig config) {
      return config.getTeam(this);
   }

   public void create(Level world) {
      if (this.get(world) == null) {
         Scoreboard board = world.getScoreboard();
         PlayerTeam team = board.addPlayerTeam(this.key);
         team.setDisplayName(Component.literal(this.name().toLowerCase(Locale.ROOT)));
         team.setAllowFriendlyFire(false);
         team.setPlayerPrefix(Component.literal(this.formatting.toString()));
         team.setPlayerSuffix(Component.literal(ChatFormatting.RESET.toString()));
      }
   }

   public boolean join(LivingEntity entity) {
      PlayerTeam team = this.get(entity.level());
      return team != null && !team.getPlayers().contains(entity.getName().getString())
         ? entity.level().getScoreboard().addPlayerToTeam(entity.getName().getString(), team)
         : false;
   }

   public boolean isEmpty(Level world) {
      return this.getMembers(world).isEmpty();
   }

   public boolean isMember(LivingEntity entity) {
      PlayerTeam team = this.get(entity.level());
      return team != null && team.getPlayers().contains(entity.getName().getString());
   }

   public List<Player> getMembers(Level world) {
      List<Player> list = Lists.newArrayList();
      PlayerTeam team = this.get(world);
      if (team != null) {
         for (String name : team.getPlayers()) {
            Player player = getPlayerByName(world, name);
            if (player != null) {
               list.add(player);
            }
         }
      }

      return list;
   }

   public Stream<Player> getMembers2(Level world) {
      return Optional.ofNullable(this.get(world))
         .<Collection<String>>map(PlayerTeam::getPlayers)
         .map(t -> t.stream().<Player>map(name -> getPlayerByName(world, name)).filter(Objects::nonNull))
         .orElseGet(Stream::empty);
   }

   // fiel: getPlayerByName na dimensao (1.7) — jogadores do nivel atual
   private static Player getPlayerByName(Level world, String name) {
      for (Player p : world.players()) {
         if (p.getName().getString().equals(name)) {
            return p;
         }
      }

      return null;
   }

   public int sum(Level world, ToIntFunction<Player> func) {
      return this.getMembers2(world).mapToInt(func).sum();
   }

   public int getSize(Level world) {
      return (int)this.getMembers2(world).count();
   }

   public int getSize(Level world, ServerFiskTagMatch match) {
      return (int)this.getMembers2(world).count();
   }

   public int getLivesLeft(Level world, ServerFiskTagMatch match) {
      return 10 - this.sum(world, DEATHS);
   }

   public int getPointsControlled(Level world, ServerFiskTagMatch match) {
      return (int)match.controlPoints.stream().map(ControlPoint::getState).map(CaptureState::getCaptureTeam).filter(this::equals).count();
   }

   public int getControlTime(Level world, ServerFiskTagMatch match) {
      return match.getControlTime(this);
   }

   public ScoreTeam swap() {
      return this == RED ? BLUE : RED;
   }

   public int getBias() {
      return this == RED ? 1 : -1;
   }

   public static ScoreTeam fromBias(double n) {
      return n > 0.0 ? RED : (n < 0.0 ? BLUE : null);
   }

   public static ScoreTeam fromMeta(int meta) {
      switch (meta) {
         case 11:
            return BLUE;
         case 14:
            return RED;
         default:
            return null;
      }
   }

   public static ScoreTeam fromOrdinal(int ordinal) {
      switch (ordinal) {
         case 0:
            return RED;
         case 1:
            return BLUE;
         default:
            return null;
      }
   }

   public static ScoreTeam get(LivingEntity entity) {
      for (ScoreTeam team : values()) {
         if (team.isMember(entity)) {
            return team;
         }
      }

      return null;
   }

   public static ScoreTeam.TeamOptional optional(final LivingEntity entity) {
      final ScoreTeam team = get(entity);
      return new ScoreTeam.TeamOptional() {
         @Override
         public ScoreTeam get() {
            return team;
         }

         @Override
         public FTTeam team() {
            return FTMapData.get(entity.level()).config().map(t -> t.getTeam(team)).orElse(null);
         }

         @Override
         public <T> T map(Function<FTTeam, T> func, T defValue) {
            FTTeam t = this.team();
            return t != null ? func.apply(t) : defValue;
         }

         @Override
         public <T> Optional<T> map(Function<FTTeam, T> func) {
            return Optional.ofNullable(this.team()).map(func);
         }
      };
   }

   public interface TeamOptional {
      ScoreTeam get();

      FTTeam team();

      <T> T map(Function<FTTeam, T> var1, T var2);

      <T> Optional<T> map(Function<FTTeam, T> var1);
   }
}
