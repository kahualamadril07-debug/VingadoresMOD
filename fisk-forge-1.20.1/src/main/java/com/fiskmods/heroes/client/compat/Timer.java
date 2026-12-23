package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.util.Timer (1.7.10). */
public class Timer {
   public float renderPartialTicks;
   public float elapsedPartialTicks;
   public int elapsedTicks;
   public float timerSpeed = 1.0F;
   public double lastHRTime;
   public double timeSyncAdjustment = 1.0D;

   public Timer(float ticksPerSecond) {
      this.renderPartialTicks = 0.0F;
   }

   public void updateTimer() { }
}
