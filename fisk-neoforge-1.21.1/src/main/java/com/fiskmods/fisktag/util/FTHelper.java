package com.fiskmods.fisktag.util;

import net.minecraft.world.level.Level;

/**
 * Port fiel de FTHelper (fisktag 1.7.10): utilidades globais do fisktag.
 * Comportamento completo (partida/sessão) na fase 5.
 */
public class FTHelper {
   public FTHelper() {
   }

   // fiel: existe partida de fisktag em andamento no mundo? (fase 5 — fisktag session)
   public static boolean isGameInProgress(Level world) {
      return false;
   }
}
