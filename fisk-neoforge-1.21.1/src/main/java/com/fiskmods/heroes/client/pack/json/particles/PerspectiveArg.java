// Port fiel do original 1.7.10 (Fase 6m) - valor por perspectiva (1a/3a pessoa).
package com.fiskmods.heroes.client.pack.json.particles;

import com.fiskmods.heroes.client.pack.json.JsonReaderFunc;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;

public class PerspectiveArg<T> {
   private Function<Boolean, T> value;
   private JsonReaderFunc<T> func;

   public PerspectiveArg(T defValue, JsonReaderFunc<T> reader) {
      this.value = t -> defValue;
      this.func = reader;
   }

   public T get(boolean firstPerson) {
      return this.value.apply(firstPerson);
   }

   public void read(JsonReader in, JsonToken next) throws IOException {
      if (next == JsonToken.BEGIN_OBJECT) {
         T fp = null;
         T tp = null;
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("fp")) {
                  fp = this.func.read(in);
               } else if (name.equals("tp")) {
                  tp = this.func.read(in);
               }
            } else {
               in.skipValue();
            }
         }

         in.endObject();
         if (fp != null && tp != null) {
            T fp1 = fp;
            T tp1 = tp;
            this.value = t -> t ? fp1 : tp1;
         }
      } else {
         T obj = this.func.read(in);
         this.value = t -> obj;
      }
   }
}
