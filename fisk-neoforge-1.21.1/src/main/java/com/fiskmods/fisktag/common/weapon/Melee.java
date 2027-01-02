package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de Melee (fisktag 1.7.10): dano corpo-a-corpo da arma FT (leitura JSON). */
public class Melee {
   public final double attackDamage;

   public Melee(double attackDamage) {
      this.attackDamage = attackDamage;
   }

   public static Melee read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      double attackDamage = 0.0;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("attackDamage") && in.peek() == JsonToken.NUMBER) {
               attackDamage = in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return attackDamage == 0.0 ? null : new Melee(attackDamage);
   }
}
