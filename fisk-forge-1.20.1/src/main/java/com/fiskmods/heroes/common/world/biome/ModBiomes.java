package com.fiskmods.heroes.common.world.biome;

import com.fiskmods.heroes.common.compat.BiomeGenBase;
import com.fiskmods.heroes.common.compat.BiomeGenBase.Height;

public class ModBiomes {
   public static final int QUANTUM_REALM_ID = 254;
   public static final int MOON_ID = 253;
   public static final BiomeGenBase QUANTUM_REALM = new BiomeGenQuantumRealm(254).setColor(3969889).setBiomeName("Quantum Realm").setDisableRain();
   public static final BiomeGenBase MOON = new BiomeGenMoon(253)
      .setColor(8421631)
      .setBiomeName("Moon")
      .setTemperatureRainfall(-1.0F, 0.0F)
      .setHeight(new Height(2.1F, 0.08F))
      .setDisableRain();

   public ModBiomes() {
   }
}
