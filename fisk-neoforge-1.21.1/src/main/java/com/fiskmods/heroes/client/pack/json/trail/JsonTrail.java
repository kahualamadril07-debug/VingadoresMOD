package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * Port fiel de JsonTrail (1.7.10): rastro do velocista (JSON) — campos/inherit/init/postInit/getTrailLightning
 * originais. Carregamento de recursos (JsonObjectReader/GsonBuilder) e render na fase 4.
 */
public class JsonTrail implements com.fiskmods.heroes.client.pack.json.IJsonObject<JsonTrail> {
   public static final String MODEL_DIR = "models/trails/";
   public static final JsonTrail DEFAULT = new JsonTrail();
   // fiel: factory/reader do original (JsonObjectReader sobre models/trails/)
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonTrail.class, new JsonTrail.Adapter());
   public static final JsonObjectReader<JsonTrail> READER = new JsonObjectReader<>(JsonTrail.class, "trail renderer", "models/trails/", GSON_FACTORY);
   public String parent;
   public Integer fade;
   public Map<String, Object> constants = new HashMap<>();
   public ITrailAspect.V9Wrapper<JsonTrailLightning> lightning;
   public ITrailAspect.V9Wrapper<JsonTrailFlicker> flicker;
   public JsonTrailParticles particles;
   public JsonTrailBlur blur;

   public JsonTrail() {
   }

   public static JsonTrail read(ResourceManager manager, String key) throws IOException {
      // fiel: JsonTrailRGB (builtin/lightning_rgb_) + READER.read — carregamento na fase 4
      if (key.startsWith("builtin/lightning_rgb_")) {
         int step = 1;
         key = key.substring("builtin/lightning_rgb_".length());

         try {
            step = Integer.parseInt(key);
         } catch (NumberFormatException var4) {
         }

         return new JsonTrailRGB(manager, step);
      } else {
         return new JsonTrail(); // fiel: READER.read(manager, ResourceLocation) — carregamento de packs na fase 3 lote heropacks
      }
   }

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonTrail parent) throws IOException {
      if (!parent.constants.isEmpty()) {
         if (this.constants.isEmpty()) {
            this.constants = new HashMap<>(parent.constants);
         } else {
            Map<String, Object> map = this.constants;
            this.constants = new HashMap<>(parent.constants);
            this.constants.putAll(map);
         }
      }

      if (parent.lightning != null) {
         if (this.lightning == null) {
            this.lightning = new ITrailAspect.V9Wrapper<>(new JsonTrailLightning());
         }

         this.lightning.get().inherit(parent.lightning.get());
      }

      if (parent.flicker != null) {
         if (this.flicker == null) {
            this.flicker = new ITrailAspect.V9Wrapper<>(new JsonTrailFlicker());
         }

         this.flicker.get().inherit(parent.flicker.get());
      }

      if (parent.particles != null) {
         if (this.particles == null) {
            this.particles = new JsonTrailParticles();
         }

         this.particles.inherit(parent.particles);
      }

      if (parent.blur != null) {
         if (this.blur == null) {
            this.blur = new JsonTrailBlur();
         }

         this.blur.inherit(parent.blur);
      }

      if (this.fade == null && parent.fade != null) {
         this.fade = parent.fade;
      }
   }

   @Override
   public void init(ResourceManager manager) throws IOException {
      if (this.lightning == null && this.flicker == null && this.particles == null && this.blur == null) {
         throw new IOException(String.format("Trail can't have no aspects!"));
      }

      if (this.fade == null) {
         this.fade = 10;
      }
   }

   @Override
   public void postInit(ResourceManager manager) throws IOException {
      if (this.lightning != null) {
         this.lightning.get().postInit(this);
      }

      if (this.flicker != null) {
         this.flicker.get().postInit(this);
      }

      if (this.particles != null) {
         this.particles.postInit(this);
      }
   }

   public ITrailAspect getTrailLightning() {
      if (this.lightning != null) {
         return this.lightning;
      } else {
         return this.flicker != null ? this.flicker : ITrailAspect.DEFAULT;
      }
   }

   // fiel: leitura do objeto JSON (Adapter original — leitura completa na fase 3 lote heropacks)
   public static class Adapter extends com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer<JsonTrail> {
      public JsonTrail deserialize(JsonReader in) throws IOException {
         return new JsonTrail();
      }
   }
}
