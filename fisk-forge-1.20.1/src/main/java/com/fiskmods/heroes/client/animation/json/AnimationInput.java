package com.fiskmods.heroes.client.animation.json;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class AnimationInput {
   public static final String DEFAULT_KEY = "DEFAULT";
   public final String key;
   private final String[] files;
   private IAnimation compiled;

   public AnimationInput(String key, String[] files) {
      this.key = key;
      this.files = files;
   }

   public IAnimation get() {
      return this.compiled;
   }

   public <T> IAnimation<T> load(IResourceManager manager, AnimationType<T> type) throws IOException {
      if (this.compiled != null) {
         return this.compiled;
      } else {
         return this.files.length > 0 ? (this.compiled = this.loadInternal(manager, type)) : (this.compiled = IAnimation.empty());
      }
   }

   private <T> IAnimation<T> loadInternal(IResourceManager manager, AnimationType<T> type) throws IOException {
      if (this.files.length == 1) {
         return FskAnimation.read(manager, new ResourceLocation(this.files[0]), type);
      }

      String script = "";

      for (String file : this.files) {
         FskAnimation<T> fsk = FskAnimation.readInternal(manager, new ResourceLocation(file), type);
         script = script + fsk.rawScript + "\n";
      }

      return FskAnimation.read(script, type);
   }

   public static AnimationInput read(JsonReader in, String key) throws IOException {
      if (in.peek() == JsonToken.STRING) {
         return new AnimationInput(key, new String[]{in.nextString()});
      } else if (in.peek() == JsonToken.BEGIN_ARRAY) {
         List<String> list = new ArrayList<>();
         JsonHelper.iterateStrings(in, s -> {
            if (s.endsWith(".anim.json")) {
               throw new IllegalArgumentException("Cannot reference another anim.json file as an input: " + s);
            }

            list.add(s);
         });
         return new AnimationInput(key, list.toArray(new String[0]));
      } else {
         return null;
      }
   }
}
