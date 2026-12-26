// Port fiel do original 1.7.10 (Fase 6m) - emissores de particulas (lista de ParticleEmitter).
// NOTA (1.21.1): init usa ResourceManager do NeoForge (era IResourceManager).
package com.fiskmods.heroes.client.pack.json.particles;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.ResourceManager;

public class JsonParticles implements IJsonObject<JsonParticles> {
   public static final String MODEL_DIR = "models/particles/emitters/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonParticles.class, new JsonParticles.Adapter());
   public static final JsonObjectReader<JsonParticles> READER = new JsonObjectReader<>(
      JsonParticles.class, "particle emitter", "models/particles/emitters/", GSON_FACTORY
   );
   public String parent;
   public List<ParticleEmitter> emitters = new ArrayList<>();

   public JsonParticles() {
   }

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonParticles parent) throws IOException {
      if (!parent.emitters.isEmpty()) {
         if (this.emitters.isEmpty()) {
            this.emitters = new ArrayList<>(parent.emitters);
         } else {
            List<ParticleEmitter> list = this.emitters;
            this.emitters = new ArrayList<>(parent.emitters);
            this.emitters.addAll(list);
         }
      }
   }

   @Override
   public void init(ResourceManager manager) throws IOException {
      if (this.emitters.isEmpty()) {
         throw new IOException(String.format("Particle emitter can't have no particles!"));
      }
   }

   public static class Adapter extends JsonTypeDeserializer<JsonParticles> {
      public Adapter() {
      }

      public JsonParticles deserialize(JsonReader in) throws IOException {
         JsonParticles particles = new JsonParticles();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  particles.parent = in.nextString();
                  continue;
               }

               if (name.equals("particles") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.BEGIN_OBJECT) {
                        particles.emitters.add(ParticleEmitter.read(in));
                     } else {
                        in.skipValue();
                     }
                  }

                  in.endArray();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return particles;
      }
   }
}
