package com.fiskmods.fisktag.common.game.experience;

import com.fiskmods.fisktag.common.game.setup.FTScoreObjective;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.scores.Score;

public class ScoreboardExperience implements Experience {
   private final Entity entity;
   private boolean isDirty;
   private int lastTotal;
   private int lastLevel;

   public ScoreboardExperience(Entity entity) {
      this.entity = entity;
   }

   public void update() {
      int total = this.getTotal();
      int level = this.getLevel();
      if (total != this.lastTotal || level != this.lastLevel) {
         if (total > Experience.xpBarCap(level)) {
            this.setTotal(0);
            this.add(total);
            total = 0;
         }

         if (total < 0) {
            this.setTotal(0);
            this.remove(-total);
            total = 0;
         }

         if (level >= 85) {
            total = 0;
            this.setTotal(0);
         }

         this.isDirty = true;
      }

      this.lastLevel = level;
      this.lastTotal = total;
   }

   @Override
   public int getTotal() {
      return FTScoreObjective.XP.getScore(this.entity).getScorePoints();
   }

   @Override
   public int getLevel() {
      return Math.min(FTScoreObjective.LEVELS.getScore(this.entity).getScorePoints(), 85);
   }

   private void set(Score score, int value) {
      if (score.getScorePoints() != value) {
         score.setScorePoints(value);
         this.isDirty = true;
      }
   }

   @Override
   public void setTotal(int total) {
      if (!this.entity.worldObj.isRemote) {
         if (total > 0 && this.getLevel() >= 85) {
            total = 0;
         }

         this.set(FTScoreObjective.XP.getScore(this.entity), this.lastTotal = total);
      }
   }

   @Override
   public void setLevel(int level) {
      if (!this.entity.worldObj.isRemote) {
         if (level > 85) {
            level = 85;
            this.setTotal(0);
         }

         this.set(FTScoreObjective.LEVELS.getScore(this.entity), this.lastLevel = level);
      }
   }

   @Override
   public boolean isDirty() {
      return this.isDirty;
   }

   @Override
   public void markDirty(boolean isDirty) {
      this.isDirty = isDirty;
   }
}
