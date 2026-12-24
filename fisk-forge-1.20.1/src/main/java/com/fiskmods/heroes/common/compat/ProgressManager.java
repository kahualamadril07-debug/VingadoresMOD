package com.fiskmods.heroes.common.compat;

/** Stub fiel de cpw.mods.fml.common.ProgressManager (1.7.10). */
public class ProgressManager {
   public static class ProgressBar {
      public final String title;
      public final int steps;
      private int step = 0;
      public ProgressBar(String title, int steps) { this.title = title; this.steps = steps; }
      public void step(String message) { this.step++; }
      public void increment() { this.step++; }
   }

   public static ProgressBar push(String title, int steps) { return new ProgressBar(title, steps); }
   public static void pop(ProgressBar bar) { }
}
