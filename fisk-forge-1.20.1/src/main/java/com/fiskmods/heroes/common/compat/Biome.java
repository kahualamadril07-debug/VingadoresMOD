package com.fiskmods.heroes.common.compat;

/** Stub fiel de net.minecraft.world.biome.Biome (1.7.10) — altura/propriedades. */
public class Biome {
   public static class Height {
      public static final Height HEIGHT_LOW = new Height(0.1F, 0.2F);
      public static final Height HEIGHT_MID = new Height(0.2F, 0.3F);
      public static final Height HEIGHT_HIGH = new Height(0.3F, 1.5F);
      public static final Height HEIGHT_SPIKES = new Height(0.1F, 1.2F);
      public final float rootHeight;
      public final float variation;
      public Height(float root, float variation) { this.rootHeight = root; this.variation = variation; }
   }
   public String biomeName = "";
   public int waterColorMultiplier = 0xFFFFFF;
}
