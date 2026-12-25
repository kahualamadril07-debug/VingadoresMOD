package com.fiskmods.heroes.common.hero.power.prop;

/** Port fiel do original 1.7.10 — adaptacoes de plataforma nos tipos net.minecraft (Entity/LivingEntity/MobEffect 1.21.1). */

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.phys.Vec3;

public class Tentacles {
   public final Vec3[] positions;

   public Tentacles(Vec3[] positions) {
      this.positions = positions;
   }

   public static Tentacles read(JsonReader in) throws IOException {
      if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<Vec3> list = new ArrayList<>();
         in.beginArray();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.BEGIN_ARRAY) {
               list.add(Vectors.create(com.fiskmods.heroes.client.pack.json.JsonHelper.readArray3f(in))); // fiel: Vectors.create(readArray3f(in))
            } else {
               in.skipValue();
            }
         }

         in.endArray();
         if (!list.isEmpty()) {
            return new Tentacles(list.toArray(new Vec3[0]));
         }
      }

      return null;
   }
}
