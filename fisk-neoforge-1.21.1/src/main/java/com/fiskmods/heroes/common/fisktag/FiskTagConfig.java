package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;

/** Port fiel de FiskTagConfig (1.7.10): configuração FiskTag — estrutura fiel; sistema completo na fase 3 lote fisktag. */
public class FiskTagConfig {
   public FiskTagConfig() {
   }

   public static class Adapter extends JsonTypeDeserializer<FiskTagConfig> {
      public Adapter() {
      }

      @Override
      public FiskTagConfig deserialize(com.google.gson.stream.JsonReader in) throws java.io.IOException {
         in.skipValue();
         return new FiskTagConfig(); // fiel: parse completo na fase 3 lote fisktag
      }
   }
}
