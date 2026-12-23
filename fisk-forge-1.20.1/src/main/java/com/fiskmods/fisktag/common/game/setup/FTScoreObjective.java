package com.fiskmods.fisktag.common.game.setup;

import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.scores.IScoreObjectiveCriteria;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.ScoreObjective;
import net.minecraft.world.level.level.Level;

public enum FTScoreObjective {
   KILLS("Kills", IScoreObjectiveCriteria.playerKillCount),
   DEATHS("Deaths", IScoreObjectiveCriteria.deathCount),
   XP("XP", IScoreObjectiveCriteria.DUMMY),
   LEVELS("Levels", IScoreObjectiveCriteria.DUMMY);

   public final String key = "fisktag_" + this.name();
   private final String displayName;
   private final IScoreObjectiveCriteria criteria;

   FTScoreObjective(String displayName, IScoreObjectiveCriteria criteria) {
      this.displayName = displayName;
      this.criteria = criteria;
   }

   FTScoreObjective(String displayName) {
      this(displayName, IScoreObjectiveCriteria.DUMMY);
   }

   public ScoreObjective get(Level world) {
      return world.getScoreboard().getObjective(this.key);
   }

   public void create(Level world) {
      if (this.get(world) == null) {
         ScoreObjective objective = world.getScoreboard().addScoreObjective(this.key, this.criteria);
         objective.setDisplayName(this.displayName);
      }
   }

   public void setDisplay(Level world, int slot) {
      world.getScoreboard().setObjectiveInDisplaySlot(slot, this.get(world));
   }

   public Score getScore(Level world, String name) {
      return world.getScoreboard().getValueFromObjective(name, this.get(world));
   }

   public Score getScore(Entity entity) {
      return this.getScore(entity.worldObj, entity.getCommandSenderName());
   }

   public int points(Entity entity) {
      return this.getScore(entity).getScorePoints();
   }

   public void set(Level world, String name, int points) {
      this.getScore(world, name).setScorePoints(points);
   }

   public void set(Entity entity, int points) {
      this.getScore(entity).setScorePoints(points);
   }

   public void reset(Entity entity) {
      this.set(entity, 0);
   }
}
