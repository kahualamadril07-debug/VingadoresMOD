package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.configuration.FTTeam;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.CaptureState;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.google.common.collect.Lists;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.ToIntBiFunction;
import java.util.function.ToIntFunction;
import java.util.stream.Stream;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public enum ScoreTeam {
   RED(EnumChatFormatting.RED),
   BLUE(EnumChatFormatting.BLUE);

   public static final ToIntFunction<EntityPlayer> KILLS = FTScoreObjective.KILLS::points;
   public static final ToIntFunction<EntityPlayer> DEATHS = FTScoreObjective.DEATHS::points;
   public static final ToIntBiFunction<EntityPlayer, ServerFiskTagMatch> POINTS = (t, u) -> u.getScore().get(t);
   public final EnumChatFormatting formatting;
   public final String key = "fisktag_" + this.name();

   ScoreTeam(EnumChatFormatting formatting) {
      this.formatting = formatting;
   }

   public String getUnlocalizedName() {
      return "fisktag.team." + this.name().toLowerCase(Locale.ROOT);
   }

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return StatCollector.func_74838_a(this.getUnlocalizedName());
   }

   public ScorePlayerTeam get(World world) {
      return world.func_96441_U().func_96508_e(this.key);
   }

   public Optional<FTTeam> getTeam(World world) {
      return FTMapData.get(world).config().map(t -> t.getTeam(this));
   }

   public FTTeam fromConfig(FiskTagConfig config) {
      return config.getTeam(this);
   }

   public void create(World world) {
      if (this.get(world) == null) {
         ScorePlayerTeam team = world.func_96441_U().func_96527_f(this.key);
         team.func_96664_a(this.name().toLowerCase(Locale.ROOT));
         team.func_96660_a(false);
         team.func_96666_b(this.formatting.toString());
         team.func_96662_c(EnumChatFormatting.RESET.toString());
      }
   }

   public boolean join(EntityLivingBase entity) {
      ScorePlayerTeam team = this.get(entity.field_70170_p);
      return team != null && !team.func_142054_a(entity.func_96124_cp())
         ? entity.field_70170_p.func_96441_U().func_151392_a(entity.func_70005_c_(), this.key)
         : false;
   }

   public boolean isEmpty(World world) {
      return this.getMembers(world).isEmpty();
   }

   public boolean isMember(EntityLivingBase entity) {
      ScorePlayerTeam team = this.get(entity.field_70170_p);
      return team != null && entity.func_142012_a(team);
   }

   public List<EntityPlayer> getMembers(World world) {
      List<EntityPlayer> list = Lists.newArrayList();
      ScorePlayerTeam team = this.get(world);
      if (team != null) {
         for (String name : team.func_96670_d()) {
            EntityPlayer player = world.func_72924_a(name);
            if (player != null) {
               list.add(player);
            }
         }
      }

      return list;
   }

   public Stream<EntityPlayer> getMembers2(World world) {
      return Optional.ofNullable(this.get(world))
         .<Collection>map(ScorePlayerTeam::func_96670_d)
         .map(t -> t.stream().<EntityPlayer>map(world::func_72924_a).filter(Objects::nonNull))
         .orElseGet(Stream::empty);
   }

   public int sum(World world, ToIntFunction<EntityPlayer> func) {
      return this.getMembers2(world).mapToInt(func).sum();
   }

   public int getSize(World world, ServerFiskTagMatch match) {
      return (int)this.getMembers2(world).count();
   }

   public int getLivesLeft(World world, ServerFiskTagMatch match) {
      return 10 - this.sum(world, DEATHS);
   }

   public int getPointsControlled(World world, ServerFiskTagMatch match) {
      return (int)match.controlPoints.stream().map(ControlPoint::getState).map(CaptureState::getCaptureTeam).filter(this::equals).count();
   }

   public int getControlTime(World world, ServerFiskTagMatch match) {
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

   public static ScoreTeam get(EntityLivingBase entity) {
      for (ScoreTeam team : values()) {
         if (team.isMember(entity)) {
            return team;
         }
      }

      return null;
   }

   public static ScoreTeam.TeamOptional optional(final EntityLivingBase entity) {
      final ScoreTeam team = get(entity);
      return new ScoreTeam.TeamOptional() {
         @Override
         public ScoreTeam get() {
            return team;
         }

         @Override
         public FTTeam team() {
            return FTMapData.get(entity.field_70170_p).config().map(t -> t.getTeam(team)).orElse(null);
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
