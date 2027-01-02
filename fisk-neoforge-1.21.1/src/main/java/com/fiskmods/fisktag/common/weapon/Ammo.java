package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de Ammo (1.7.10). */
public class Ammo {
   public final int amount;
   public final int reloadTime;

   public Ammo(int amount, int reloadTime) {
      this.amount = amount;
      this.reloadTime = reloadTime;
   }

   public boolean usesAmmo() {
      return this.amount > 0;
   }

   public static Ammo read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      int amount = 10;
      int reloadTime = 20;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("amount") && in.peek() == JsonToken.NUMBER) {
               amount = (int)in.nextDouble();
               continue;
            }

            if (name.equals("reloadTime") && in.peek() == JsonToken.NUMBER) {
               reloadTime = (int)in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Ammo(amount, reloadTime);
   }
}
