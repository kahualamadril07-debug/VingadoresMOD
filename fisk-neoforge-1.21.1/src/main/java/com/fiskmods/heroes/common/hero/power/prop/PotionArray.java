package com.fiskmods.heroes.common.hero.power.prop;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma nos tipos net.minecraft (Entity/LivingEntity/MobEffect 1.21.1). */

import com.fiskmods.heroes.common.data.effect.EffectRegistry;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.effect.MobEffect;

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
            MobEffect potion;
            if (id >= 0 && (potion = net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.byId(id)) != null) {
               list.add(id);
            } else {
               HeroPackEngine.warnWithPath("Unknown PotionEffect with id {}", id);
            }
         } else if (in.peek() == JsonToken.STRING) {
            String name = in.nextString();
            MobEffect potion;
            if ((potion = EffectRegistry.get(name)) != null) {
               list.add(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getId(potion));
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
