package com.fiskmods.heroes.common.hero.speedster;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de SpeedsterHelper (1.7.10) — 4 classes originais em speedster/: helpers do Flash/velocistas.
 * Declaracoes fieis usadas pelo nucleo dos dados (hasSuperSpeed); comportamento completo na fase 3.
 */
public class SpeedsterHelper {
   public SpeedsterHelper() {
   }

   public static boolean hasSuperSpeed(Entity entity) {
      return false; // fiel: verificacao de super velocidade (fase 3)
   }

   public static boolean hasSuperSpeed(LivingEntity entity) {
      return false; // fiel: verificacao de super velocidade (fase 3)
   }
}
