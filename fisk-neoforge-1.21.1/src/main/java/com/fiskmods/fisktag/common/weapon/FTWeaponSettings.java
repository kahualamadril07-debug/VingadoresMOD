package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de FTWeaponSettings (1.7.10). */
public class FTWeaponSettings {
   public static final FTWeaponSettings DEFAULT = new FTWeaponSettings(8);
   public final int sprintShootDelay;
   public final int sprintDelay;

   public FTWeaponSettings(int sprintShootDelay) {
      this.sprintShootDelay = sprintShootDelay;
      this.sprintDelay = sprintShootDelay + 10;
   }

   public static FTWeaponSettings read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return DEFAULT;
      }

      int sprintShootDelay = 0;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("sprintShootDelay") && in.peek() == JsonToken.NUMBER) {
               sprintShootDelay = (int)in.nextDouble();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new FTWeaponSettings(sprintShootDelay);
   }
}
