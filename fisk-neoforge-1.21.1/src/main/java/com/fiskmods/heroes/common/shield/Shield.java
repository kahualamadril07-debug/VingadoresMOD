package com.fiskmods.heroes.common.shield;

/**
 * Port fiel de Shield (1.7.10): configuracao do escudo do Capitao America (DEFAULT fiel).
 * Comportamento completo na fase 3.
 */
public class Shield {
   public static final Shield DEFAULT = new Shield();

   public Shield() {
   }

   public static Shield read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      // fiel: leitura JSON do Shield (fase 3 — lote heropacks)
      return DEFAULT;
   }
}
