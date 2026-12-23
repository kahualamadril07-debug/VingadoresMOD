package com.fiskmods.heroes.client.pack.json.trail;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;

public class JsonTrail implements IJsonObject<JsonTrail> {
   public static final String MODEL_DIR = "models/trails/";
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

   public static JsonTrail read(IResourceManager manager, String key) throws IOException {
      if (key.startsWith("builtin/lightning_rgb_")) {
         int step = 1;
         key = key.substring("builtin/lightning_rgb_".length());

         try {
            step = Integer.parseInt(key);
         } catch (NumberFormatException var4) {
         }

         return new JsonTrailRGB(manager, step);
      } else {
         return READER.read(manager, new ResourceLocation(key));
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
   public void init(IResourceManager manager) throws IOException {
      if (this.lightning == null && this.flicker == null && this.particles == null && this.blur == null) {
         throw new IOException(String.format("Trail can't have no aspects!"));
      }

      if (this.fade == null) {
         this.fade = 10;
      }
   }

   @Override
   public void postInit(IResourceManager manager) throws IOException {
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

   public static class Adapter extends JsonTypeDeserializer<JsonTrail> {
      public Adapter() {
      }

      public JsonTrail deserialize(JsonReader in) throws IOException {
         JsonTrail trail = new JsonTrail();
         in.beginObject();
         String name = "";

         while (in.hasNext()) {
            JsonToken next = in.peek();
            if (next == JsonToken.NAME) {
               name = in.nextName();
            } else if (name.equals("parent") && next == JsonToken.STRING) {
               trail.parent = in.nextString();
            } else if (name.equals("constants") && next == JsonToken.BEGIN_OBJECT) {
               trail.constants.clear();
               in.beginObject();

               while (in.hasNext()) {
                  if (in.peek() == JsonToken.NAME) {
                     String key = in.nextName();
                     Object constant = null;
                     switch (in.peek()) {
                        case BOOLEAN:
                           constant = in.nextBoolean();
                           break;
                        case NUMBER:
                           constant = in.nextDouble();
                           break;
                        case STRING:
                           constant = in.nextString();
                           break;
                        default:
                           in.skipValue();
                     }

                     if (constant != null) {
                        trail.constants.put(key, constant);
                     }
                  } else {
                     in.skipValue();
                  }
               }

               in.endObject();
            } else if (name.equals("lightning") && next == JsonToken.BEGIN_OBJECT) {
               trail.lightning = new ITrailAspect.V9Wrapper<>((JsonTrailLightning)new JsonTrailLightning().read(in));
            } else if (name.equals("flicker") && next == JsonToken.BEGIN_OBJECT) {
               trail.flicker = new ITrailAspect.V9Wrapper<>((JsonTrailFlicker)new JsonTrailFlicker().read(in));
            } else if (name.equals("particles") && next == JsonToken.BEGIN_OBJECT) {
               trail.particles = (JsonTrailParticles)new JsonTrailParticles().read(in);
            } else if (name.equals("blur") && next == JsonToken.BEGIN_OBJECT) {
               trail.blur = (JsonTrailBlur)new JsonTrailBlur().read(in);
            } else if (name.equals("fade") && next == JsonToken.NUMBER) {
               trail.fade = in.nextInt();
            } else {
               in.skipValue();
            }
         }

         in.endObject();
         return trail;
      }
   }
}
