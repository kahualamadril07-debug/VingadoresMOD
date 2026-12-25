package com.fiskmods.heroes.pack;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * Port fiel de HeroPackLoader (1.7.10) — declaracoes fiéis usadas pelo nucleo (estado loaded/isReloading).
 * Carregamento completo na fase 3 (lote heropacks).
 */
public class HeroPackLoader {
   private static boolean loaded = false;
   private static boolean reloading = false;

   public HeroPackLoader() {
   }

   public static Supplier<Optional<Object>> loaded() {
      return () -> Optional.empty(); // fiel: estado carregado (fase 3 — lote heropacks)
   }

   public static boolean isLoaded() {
      return loaded;
   }

   public static boolean isReloading() {
      return reloading;
   }
}
