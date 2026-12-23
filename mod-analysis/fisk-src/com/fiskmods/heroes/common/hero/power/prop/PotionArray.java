package com.fiskmods.heroes.common.hero.power.prop;

import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.potion.Potion;

public class PotionArray {
   public PotionArray() {
   }

   public static Integer[] read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_ARRAY) {
         return null;
      }

      List<Integer> list = new ArrayList<>();
      in.beginArray();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NUMBER) {
            int id = (int)in.nextDouble();
            Potion potion;
            if (id >= 0 && id < Potion.field_76425_a.length && (potion = Potion.field_76425_a[id]) != null) {
               list.add(id);
            } else {
               HeroPackEngine.warnWithPath("Unknown PotionEffect with id {}", id);
            }
         } else if (in.peek() == JsonToken.STRING) {
            String name = in.nextString();
            Potion potion;
            if ((potion = EffectRegistry.get(name)) != null) {
               list.add(potion.field_76415_H);
            } else {
               HeroPackEngine.warnWithPath("Unknown PotionEffect '{}'", name);
            }
         } else {
            in.skipValue();
         }
      }

      in.endArray();
      return list.toArray(new Integer[0]);
   }
}
