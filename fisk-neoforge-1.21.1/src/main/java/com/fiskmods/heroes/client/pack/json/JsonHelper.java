package com.fiskmods.heroes.client.pack.json;

import com.google.gson.stream.JsonReader;
import java.io.IOException;

/** Port fiel de JsonHelper (1.7.10): leitura de arrays JSON — métodos originais. */
public class JsonHelper {
   public JsonHelper() {
   }

   // fiel: array de 3 floats do JSON (lógica original)
   public static float[] readArray3f(JsonReader in) throws IOException {
      float[] array = new float[3];
      in.beginArray();

      for (int i = 0; i < 3; i++) {
         array[i] = (float)in.nextDouble();
      }

      in.endArray();
      return array;
   }
}
