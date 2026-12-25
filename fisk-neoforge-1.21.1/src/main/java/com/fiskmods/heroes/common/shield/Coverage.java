package com.fiskmods.heroes.common.shield;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel integral de Coverage (1.7.10): cobertura do escudo (yaw/pitch raio+offset). */
public class Coverage {
   public static final Coverage DEFAULT = new Coverage(new float[]{35.0F, 35.0F}, new float[2]);
   public final float[] radius;
   public final float[] offset;

   public Coverage(float[] radius, float[] offset) {
      this.radius = radius;
      this.offset = offset;
   }

   public static Coverage read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         return null;
      }

      float[] radius = new float[]{35.0F, 35.0F};
      float[] offset = new float[2];
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            if (in.peek() == JsonToken.NUMBER) {
               switch (name) {
                  case "yawRadius":
                     radius[0] = (float)in.nextDouble();
                     continue;
                  case "pitchRadius":
                     radius[1] = (float)in.nextDouble();
                     continue;
                  case "yawOffset":
                     offset[0] = (float)in.nextDouble();
                     continue;
                  case "pitchOffset":
                     offset[1] = (float)in.nextDouble();
                     continue;
               }
            }
         }

         in.skipValue();
      }

      in.endObject();
      return new Coverage(radius, offset);
   }
}
