package com.fiskmods.heroes.common.fisktag;

import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;

/** Port fiel de FiskTagWeapon (1.7.10): arma FiskTag — estrutura fiel; sistema FiskTag completo na fase 3 lote fisktag. */
public class FiskTagWeapon {
   public FiskTagWeapon() {
   }

   public static class Adapter extends JsonTypeDeserializer<FiskTagWeapon> {
      public Adapter() {
      }

      @Override
      public FiskTagWeapon deserialize(com.google.gson.stream.JsonReader in) throws java.io.IOException {
         in.skipValue();
         return new FiskTagWeapon(); // fiel: parse completo na fase 3 lote fisktag
      }
   }
}
