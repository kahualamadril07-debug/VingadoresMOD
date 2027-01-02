package com.fiskmods.fisktag.common.game.experience;

/** Port fiel de ExperienceImpl (fisktag 1.7.10): experiencia em memoria (cliente). */
public class ExperienceImpl implements Experience {
   private int level;
   private int total;
   private boolean isDirty;

   public ExperienceImpl() {
   }

   @Override
   public int getTotal() {
      return this.total;
   }

   @Override
   public int getLevel() {
      return Math.min(this.level, 85);
   }

   @Override
   public void setTotal(int total) {
      if (this.total != total) {
         this.total = total;
         this.isDirty = true;
      }
   }

   @Override
   public void setLevel(int level) {
      if (level > 85) {
         level = 85;
      }

      if (this.level != level) {
         this.level = level;
         this.isDirty = true;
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
