// Port fiel do original 1.7.10 (Fase 6a) - animacao composta de .anim.json.
package com.fiskmods.heroes.client.animation.json;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.google.common.collect.Iterators;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * NOTA (1.21.1): IResourceManager vira ResourceManager. O inherit vazio do
 * original usa o default do IJsonObject do port (getParent sempre null aqui).
 */
public class JsonAnimation<T> implements IJsonObject<JsonAnimation<T>>, IAnimation<T> {
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonAnimation.class, new JsonAnimation.Adapter());
   private static final Map<AnimationType, JsonObjectReader> READERS = new HashMap<>();
   private final Map<String, AnimationInput> inputs = new HashMap<>();
   private final AnimationSequence sequence = new AnimationSequence();
   private final List<IAnimation<T>> currAnimations = new ArrayList<>();

   public JsonAnimation() {
   }

   public static <T> JsonObjectReader<JsonAnimation<T>> getReader(AnimationType<T> type) {
      return (JsonObjectReader<JsonAnimation<T>>)READERS.computeIfAbsent(
         type, k -> (JsonObjectReader)new JsonObjectReader<>(JsonAnimation.class, "anim.json animation", "models/animations/", GSON_FACTORY).disableCaching()
      );
   }

   @Override
   public String getParent() {
      return null;
   }

   public void load(ResourceManager manager, AnimationType<T> type) throws IOException {
      for (Entry<String, AnimationInput> e : this.inputs.entrySet()) {
         e.getValue().load(manager, type);
      }
   }

   public IAnimation<T> get() {
      return this.inputs.size() == 1 ? ((AnimationInput)Iterators.get(this.inputs.values().iterator(), 0)).get() : this;
   }

   @Override
   public void init(String[] varNames) {
      this.inputs.values().forEach(t -> t.get().init(varNames));
   }

   @Override
   public void addListener(BiConsumer<String, double[]> listener) {
      this.inputs.values().forEach(t -> t.get().addListener(listener));
   }

   @Override
   public void setup(T setup) {
      this.inputs.values().forEach(t -> t.get().setup(setup));
   }

   @Override
   public void set(int index, double value) {
      this.currAnimations.forEach(t -> t.set(index, value));
   }

   @Override
   public IAnimation<T> prime(float... data) {
      this.currAnimations.clear();

      for (AnimationInput input : this.inputs.values()) {
         float[] array = Arrays.copyOf(data, data.length);
         if (this.sequence.apply(input, array)) {
            input.get().prime(array);
            this.currAnimations.add(input.get());
         }

      }

      return this;
   }

   @Override
   public IAnimation<T> acceptData() {
      this.currAnimations.forEach(IAnimation::acceptData);
      return this;
   }

   @Override
   public void apply(T model) {
      this.currAnimations.forEach(t -> t.apply(model));
   }

   @Override
   public void run() {
      this.currAnimations.forEach(IAnimation::run);
   }

   public static class Adapter extends JsonTypeDeserializer<JsonAnimation> {
      public Adapter() {
      }

      public JsonAnimation deserialize(JsonReader in) throws IOException {
         JsonAnimation<?> anim = new JsonAnimation();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("inputs")) {
                  if (in.peek() == JsonToken.BEGIN_OBJECT) {
                     in.beginObject();

                     while (in.hasNext()) {
                        if (in.peek() == JsonToken.NAME) {
                           AnimationInput input = AnimationInput.read(in, name = in.nextName());
                           if (input != null) {
                              anim.inputs.put(name, input);
                              continue;
                           }
                        }

                        in.skipValue();
                     }

                     in.endObject();
                     continue;
                  }

                  AnimationInput input = AnimationInput.read(in, "DEFAULT");
                  if (input != null) {
                     anim.inputs.put(input.key, input);
                     continue;
                  }
               } else if (name.equals("sequence")) {
                  anim.sequence.read(in);
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return anim;
      }
   }
}
