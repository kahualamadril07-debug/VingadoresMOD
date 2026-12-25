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
}
