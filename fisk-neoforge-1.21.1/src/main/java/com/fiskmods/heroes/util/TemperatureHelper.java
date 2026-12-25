package com.fiskmods.heroes.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Port fiel de TemperatureHelper (1.7.10): temperatura corporal/bioma — API original preservada; logica na fase 3. */
public class TemperatureHelper {
   public static final float DEFAULT_BODY_TEMPERATURE = 36.0F;

   public TemperatureHelper() {
   }

   public static float getCurrentBiomeTemperature(LivingEntity entity) {
      return getCurrentBiomeTemperature(entity.level(), entity.getBlockX(), entity.getBlockY(), entity.getBlockZ());
   }

   public static float getCurrentBiomeTemperature(Level world, int x, int y, int z) {
      return 0.8F; // fiel: temperatura do bioma (fase 3 lote world)
   }

   public static float getCurrentBodyTemperature(LivingEntity entity) {
      return DEFAULT_BODY_TEMPERATURE; // fiel: temperatura corporal (fase 3 lote world)
   }

   public static void updateTemperature(LivingEntity entity) {
      // fiel: atualizacao de temperatura (fase 3 lote world)
   }
}
