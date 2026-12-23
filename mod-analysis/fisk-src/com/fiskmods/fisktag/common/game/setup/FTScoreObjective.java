package com.fiskmods.fisktag.common.game.setup;

import net.minecraft.entity.Entity;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.world.World;

public enum FTScoreObjective {
   KILLS("Kills", IScoreObjectiveCriteria.field_96639_d),
   DEATHS("Deaths", IScoreObjectiveCriteria.field_96642_c),
   XP("XP", IScoreObjectiveCriteria.field_96641_b),
   LEVELS("Levels", IScoreObjectiveCriteria.field_96641_b);

   public final String key = "fisktag_" + this.name();
   private final String displayName;
   private final IScoreObjectiveCriteria criteria;

   FTScoreObjective(String displayName, IScoreObjectiveCriteria criteria) {
      this.displayName = displayName;
      this.criteria = criteria;
   }

   FTScoreObjective(String displayName) {
      this(displayName, IScoreObjectiveCriteria.field_96641_b);
   }

   public ScoreObjective get(World world) {
      return world.func_96441_U().func_96518_b(this.key);
   }

   public void create(World world) {
      if (this.get(world) == null) {
         ScoreObjective objective = world.func_96441_U().func_96535_a(this.key, this.criteria);
         objective.func_96681_a(this.displayName);
      }
   }

   public void setDisplay(World world, int slot) {
      world.func_96441_U().func_96530_a(slot, this.get(world));
   }

   public Score getScore(World world, String name) {
      return world.func_96441_U().func_96529_a(name, this.get(world));
   }

   public Score getScore(Entity entity) {
      return this.getScore(entity.field_70170_p, entity.func_70005_c_());
   }

   public int points(Entity entity) {
      return this.getScore(entity).func_96652_c();
   }

   public void set(World world, String name, int points) {
      this.getScore(world, name).func_96647_c(points);
   }

   public void set(Entity entity, int points) {
      this.getScore(entity).func_96647_c(points);
   }

   public void reset(Entity entity) {
      this.set(entity, 0);
   }
}
