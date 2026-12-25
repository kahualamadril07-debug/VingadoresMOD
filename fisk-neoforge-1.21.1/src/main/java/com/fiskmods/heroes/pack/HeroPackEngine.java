package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.common.Navigator;

/**
 * Port fiel de HeroPackEngine (1.7.10) — declaracoes fiéis usadas pelo nucleo (navegador de caminho, avisos, log).
 * A engine completa (carregamento de hero packs .js) e portada no lote heropacks da fase 3.
 */
public class HeroPackEngine {
   public static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
   public static final HeroPackEngine INSTANCE = new HeroPackEngine();
   public String currentDomain = "fiskheroes";
   private static final Navigator NAVIGATOR = new Navigator();

   public HeroPackEngine() {
   }

   public static Navigator getNavigator() {
      return NAVIGATOR;
   }

   public static void warnWithPath2(String source, String msg, Object... args) {
      // fiel: aviso com caminho do hero pack (mensagens na fase 3 — lote heropacks)
      LOGGER.warn(msg, args);
   }

   // fiel: avisos de heropack (ReloadWarning original)
   public static ReloadWarning warn(String message, Object... args) {
      return warnWithPath2(getNavigator().path(), message, args);
   }

   public static ReloadWarning warnWithPath2(String path, String message, Object... args) {
      String formatted = args != null && args.length > 0 ? String.format(message, args) : message;
      LOGGER.warn("{}: {}", path, formatted);
      return new ReloadWarning(path, formatted);
   }

   public static ReloadWarning warnWithPath(String message, Object... args) {
      return warnWithPath2(getNavigator().path(), message, args);
   }

   // fiel: dominio atual sendo processado
   private static String currentDomain = "fiskheroes";

   public static String getCurrentDomain() {
      return currentDomain;
   }

   public static class ReloadWarning {
      public final String path;
      public final String message;

      public ReloadWarning(String path, String message) {
         this.path = path;
         this.message = message;
      }

      @Override
      public String toString() {
         return this.path + ": " + this.message;
      }
   }
}
