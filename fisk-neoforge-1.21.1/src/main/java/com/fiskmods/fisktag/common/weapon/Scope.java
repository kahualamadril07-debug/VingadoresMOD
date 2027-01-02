package com.fiskmods.fisktag.common.weapon;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de Scope (1.7.10). */
public class Scope {
   public final float zoom;
   public final int damageBonus;
   public final int headshotDamageBonus;
   public final boolean allowHeadshots;

   public Scope(float zoom, int damageBonus, int headshotDamageBonus, boolean allowHeadshots) {
      this.zoom = zoom;
      this.damageBonus = damageBonus;
      this.headshotDamageBonus = headshotDamageBonus;
      this.allowHeadshots = allowHeadshots;
   }

   public static Scope read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return null;
      }

      float zoom = 1.0F;
      int damageBonus = 0;
      int headshotDamageBonus = 0;
      boolean allowHeadshots = false;
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (name.equals("zoom") && in.peek() == JsonToken.NUMBER) {
               zoom = (float)in.nextDouble();
               continue;
            }

            if (name.equals("damageBonus") && in.peek() == JsonToken.NUMBER) {
               damageBonus = (int)in.nextDouble();
               continue;
            }

            if (name.equals("headshotDamageBonus") && in.peek() == JsonToken.NUMBER) {
               headshotDamageBonus = (int)in.nextDouble();
               continue;
            }

            if (name.equals("allowHeadshots") && in.peek() == JsonToken.BOOLEAN) {
               allowHeadshots = in.nextBoolean();
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Scope(zoom, damageBonus, headshotDamageBonus, allowHeadshots);
   }
}
