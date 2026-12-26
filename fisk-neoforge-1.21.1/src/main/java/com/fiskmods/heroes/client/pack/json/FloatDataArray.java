// Port fiel do original 1.7.10 (Fase 6e) - vetor de FloatData (dados de animacao multi-canal).
package com.fiskmods.heroes.client.pack.json;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.Entity;

public class FloatDataArray {
   public static final FloatDataArray EMPTY = new FloatDataArray();
   private final FloatData[] backingArray;

   public FloatDataArray(FloatData... array) {
      this.backingArray = array;
   }

   public float[] get(Entity entity, float defValue) {
      float[] afloat = new float[this.length()];

      for (int i = 0; i < this.length(); i++) {
         afloat[i] = this.get(i).get(entity, defValue);
      }

      return afloat;
   }

   public FloatData get(int index) {
      return this.backingArray[index];
   }

   public int length() {
      return this.backingArray.length;
   }

   public static FloatDataArray read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_ARRAY) {
         return new FloatDataArray(FloatData.read(in));
      }

      List<FloatData> list = new ArrayList<>();
      in.beginArray();

      while (in.hasNext()) {
         list.add(FloatData.read(in));
      }

      in.endArray();
      return new FloatDataArray(list.toArray(new FloatData[0]));
   }
}
