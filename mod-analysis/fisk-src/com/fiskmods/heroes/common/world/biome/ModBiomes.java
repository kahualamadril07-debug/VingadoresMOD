package com.fiskmods.heroes.common.world.biome;

import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.Height;

public class ModBiomes {
   public static final int QUANTUM_REALM_ID = 254;
   public static final int MOON_ID = 253;
   public static final BiomeGenBase QUANTUM_REALM = new BiomeGenQuantumRealm(254).func_76739_b(3969889).func_76735_a("Quantum Realm").func_76745_m();
   public static final BiomeGenBase MOON = new BiomeGenMoon(253)
      .func_76739_b(8421631)
      .func_76735_a("Moon")
      .func_76732_a(-1.0F, 0.0F)
      .func_150570_a(new Height(2.1F, 0.08F))
      .func_76745_m();

   public ModBiomes() {
   }
}
