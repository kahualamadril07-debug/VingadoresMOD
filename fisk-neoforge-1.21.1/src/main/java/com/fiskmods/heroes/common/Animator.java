package com.fiskmods.heroes.common;

import com.fiskmods.heroes.common.event.ClientRenderHandler;

/** Port fiel de Animator (fisktag/heroes 1.7.10): sequenciador de estágios para animações de HUD. */
public class Animator {
   private int maxTime;
   private int time;

   private Animator() {
   }

   public static Animator create() {
      return new Animator();
   }

   public Animator delay(int delay) {
      this.maxTime += delay;
      return this;
   }

   public Animator.Stage stage(int duration) {
      Animator.Stage stage = new Animator.Stage(this.maxTime, duration);
      this.maxTime += duration;
      return stage;
   }

   public int get() {
      return this.time;
   }

   public boolean isInProgress() {
      return this.time > 0;
   }

   public boolean advance() {
      if (this.time > 0) {
         this.time--;
         return true;
      } else {
         return false;
      }
   }

   public void start() {
      this.time = this.maxTime;
   }

   public void stop() {
      this.time = 0;
   }

   public class Stage {
      private final int startTime;
      private final int duration;

      public Stage(int startTime, int duration) {
         this.startTime = startTime;
         this.duration = duration;
      }

      public void start() {
         Animator.this.time = Animator.this.maxTime - this.startTime;
      }

      public float interp() {
         float frame = Animator.this.maxTime - Animator.this.time + ClientRenderHandler.renderTick - 1.0F;
         return frame > this.startTime ? (frame <= this.startTime + this.duration ? (frame - this.startTime) / this.duration : 1.0F) : 0.0F;
      }

      public float get() {
         float frame = Animator.this.maxTime - Animator.this.time;
         return frame > this.startTime ? (frame <= this.startTime + this.duration ? (frame - this.startTime) / this.duration : 1.0F) : 0.0F;
      }
   }
}
