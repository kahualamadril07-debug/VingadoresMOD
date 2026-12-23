package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.FTScoreboard;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.mode.GamemodeKingOfTheHill;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Comparator;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public enum WinCondition {
   KILLS("kills", ScoreFunction.create(ScoreTeam.KILLS, FTScoreboard.COMPARING_KILLS)),
   MEMBERS("members", ScoreFunction.teamOnly(ScoreTeam::getSize)),
   LIVES("lives", ScoreFunction.teamOnly(ScoreTeam::getLivesLeft)),
   CONTROLPOINTS("controlpoints", ScoreFunction.teamOnly(ScoreTeam::getPointsControlled)),
   CONTROLTIME("controltime", ScoreFunction.teamOnly(ScoreTeam::getControlTime), GamemodeKingOfTheHill.SCORE_FORMAT),
   POINTS("points", ScoreFunction.create(ScoreTeam.POINTS, FTScoreboard.COMPARING_SCORE));

   public final String name;
   private final ScoreFunction func;
   private final ScoreFormat format;

   WinCondition(String name, ScoreFunction func, ScoreFormat format) {
      this.name = name;
      this.func = func;
      this.format = format;
   }

   WinCondition(String name, ScoreFunction func) {
      this(name, func, ScoreFormat.of(String::valueOf));
   }

   public String getUnlocalizedName() {
      return "fisktag.ingame.score." + this.name;
   }

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return I18n.func_135052_a(this.getUnlocalizedName(), new Object[0]);
   }

   public int eval(EntityPlayer player, ServerFiskTagMatch match) {
      return this.func.get(player, match);
   }

   public int eval(World world, ServerFiskTagMatch match, ScoreTeam team) {
      return this.func.get(team, world, match);
   }

   public Comparator<EntityPlayer> comparator(ServerFiskTagMatch match) {
      return Comparator.comparingInt(t -> this.eval(t, match));
   }

   public Comparator<FTScoreboard.Entry> comparator() {
      return this.func.comparator();
   }

   public ScoreFormat scoreFormat() {
      return this.format;
   }
}
