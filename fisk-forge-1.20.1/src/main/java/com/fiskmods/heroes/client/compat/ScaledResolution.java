package com.fiskmods.heroes.client.compat;

/** Stub fiel de net.minecraft.client.gui.ScaledResolution (1.7.10). */
public class ScaledResolution {
   private int scaledWidth;
   private int scaledHeight;
   private double scaledWidthD;
   private double scaledHeightD;
   private int scaleFactor;

   public ScaledResolution(Object mc) {
      updateScaleFactor();
   }

   public void updateScaleFactor() {
      this.scaledWidth = 854;
      this.scaledHeight = 480;
      this.scaledWidthD = 854.0D;
      this.scaledHeightD = 480.0D;
      this.scaleFactor = 2;
   }

   public int getScaledWidth() { return this.scaledWidth; }
   public int getScaledHeight() { return this.scaledHeight; }
   public double getScaledWidth_double() { return this.scaledWidthD; }
   public double getScaledHeight_double() { return this.scaledHeightD; }
   public int getScaleFactor() { return this.scaleFactor; }
}
