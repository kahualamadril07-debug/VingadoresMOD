package com.fiskmods.heroes.common.compat;

import java.util.ArrayList;
import java.util.List;

/** Classe abstrata fiel de net.minecraft.world.biome.BiomeGenBase (1.7.10) — Biome do vanilla 1.20.1 e final. */
public abstract class BiomeGenBase {
   public String biomeName;
   public int color;
   public int waterColorMultiplier;
   public float minHeight;
   public float maxHeight;
   public float temperature;
   public float rainfall;
   public int biomeID;
   public boolean enableSnow;
   public boolean enableRain;
   public Object field_76752_A;
   public Object field_76753_B;
   public List spawnableMonsterList = new ArrayList();
   public List spawnableCreatureList = new ArrayList();
   public List spawnableWaterCreatureList = new ArrayList();

   public BiomeGenBase setTemperatureRainfall(float temp, float rain) {
      this.temperature = temp;
      this.rainfall = rain;
      return this;
   }
   public BiomeGenBase setMinMaxHeight(float min, float max) {
      this.minHeight = min;
      this.maxHeight = max;
      return this;
   }
   public BiomeGenBase setEnableSnow() { this.enableSnow = true; return this; }
   public BiomeGenBase setDisableRain() { this.enableRain = false; return this; }
   public BiomeGenBase setBiomeName(String name) { this.biomeName = name; return this; }
   public BiomeGenBase setColor(int color) { this.color = color; return this; }
   public BiomeGenBase setWaterColorMultiplier(int color) { this.waterColorMultiplier = color; return this; }
   public BiomeDecorator createBiomeDecorator() { return new BiomeDecorator(); }
   public int getIntRainfall() { return (int) (this.rainfall * 65536.0F); }
   public float getFloatTemperature(int x, int y, int z) { return this.temperature; }

   public static class Height {
      public float height;
      public float variation;

      public Height(float height, float variation) {
         this.height = height;
         this.variation = variation;
      }
   }
}
