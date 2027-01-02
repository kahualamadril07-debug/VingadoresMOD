package com.fiskmods.fisktag.common.weapon.activation;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel de ActivationSlowed (1.7.10). */
public abstract class ActivationSlowed implements Activation {
   private float moveSlowdown = 0.8F;

   public ActivationSlowed() {
   }

   public float getMoveSlowdown() {
      return this.moveSlowdown;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("moveSlowdown") && in.peek() == JsonToken.NUMBER) {
         this.moveSlowdown = (float)in.nextDouble();
      } else {
         in.skipValue();
      }
   }
}
