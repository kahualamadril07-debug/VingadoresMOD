package com.fiskmods.fisktag.common.game.setup;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ScoreAccess;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/**
 * Port fiel de FTScoreObjective (fisktag 1.7.10): objetivos de placar do fisktag (kills/deaths/xp/levels).
 *
 * <p>NOTA (1.21.1): os criteria internos do 1.7 (kills/deaths/dummy) viram DUMMY — os valores
 * destes objetivos são escritos pelo código do modo de jogo, não pela contagem vanilla;
 * Score vira ScoreAccess (getOrCreatePlayerScore, como o getScore do 1.7 que criava a entrada);
 * o refactor de scoreboard do 1.21 renomeia ScoreObjective para Objective, move RenderType para
 * ObjectiveCriteria.RenderType e o slot int vira DisplaySlot (values()[slot] = ids 0/1/2).</p>
 */
public enum FTScoreObjective {
   KILLS("Kills", ObjectiveCriteria.DUMMY),
   DEATHS("Deaths", ObjectiveCriteria.DUMMY),
   XP("XP", ObjectiveCriteria.DUMMY),
   LEVELS("Levels", ObjectiveCriteria.DUMMY);

   public final String key = "fisktag_" + this.name();
   private final String displayName;
   private final ObjectiveCriteria criteria;

   FTScoreObjective(String displayName, ObjectiveCriteria criteria) {
      this.displayName = displayName;
      this.criteria = criteria;
   }

   FTScoreObjective(String displayName) {
      this(displayName, ObjectiveCriteria.DUMMY);
   }

   public Objective get(Level world) {
      return world.getScoreboard().getObjective(this.key);
   }

   public void create(Level world) {
      Scoreboard scoreboard = world.getScoreboard();
      if (this.get(world) == null) {
         scoreboard.addObjective(this.key, this.criteria, Component.literal(this.displayName), ObjectiveCriteria.RenderType.INTEGER, true, null);
      }
   }

   public void setDisplay(Level world, int slot) {
      world.getScoreboard().setDisplayObjective(DisplaySlot.values()[slot], this.get(world));
   }

   public ScoreAccess getScore(Level world, String name) {
      return world.getScoreboard().getOrCreatePlayerScore(ScoreHolder.forNameOnly(name), this.get(world));
   }

   public ScoreAccess getScore(Entity entity) {
      return this.getScore(entity.level(), entity.getName().getString());
   }

   public int points(Entity entity) {
      return this.getScore(entity).get();
   }

   public void set(Level world, String name, int points) {
      this.getScore(world, name).set(points);
   }

   public void set(Entity entity, int points) {
      this.getScore(entity).set(points);
   }

   public void reset(Entity entity) {
      this.set(entity, 0);
   }
}
