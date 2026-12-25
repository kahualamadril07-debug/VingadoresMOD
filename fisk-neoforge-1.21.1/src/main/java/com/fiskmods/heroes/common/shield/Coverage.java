package com.fiskmods.heroes.common.shield;

/** Port fiel de Coverage (1.7.10): cobertura do escudo (DEFAULT fiel). Comportamento na fase 3. */
public class Coverage {
   public static final Coverage DEFAULT = new Coverage();

   public Coverage() {
   }

   public static Coverage read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      // fiel: leitura JSON do Coverage (fase 3 — lote heropacks)
      return DEFAULT;
   }
}
