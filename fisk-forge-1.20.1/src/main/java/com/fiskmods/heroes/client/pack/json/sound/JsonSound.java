package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.server.packs.resources.language.IResourceManager;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;

public class JsonSound implements IJsonObject<JsonSound> {
   public static final String EVENT_DIR = "events/sounds/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonSound.class, new JsonSound.Adapter());
   public static final JsonObjectReader<JsonSound> READER = new JsonObjectReader<>(JsonSound.class, "sound event", "events/sounds/", GSON_FACTORY);
   public String parent;
   public String sound;
   public SoundCondition condition = SoundCondition.ALWAYS;
   public FloatData volume = FloatData.NULL;
   public FloatData pitch = FloatData.NULL;
   public Boolean loop;
   public Boolean scale;
   public Boolean isStatic;
   public Integer delay;
   public Integer fadeIn;
   public Integer fadeOut;
   private String overridePath;
   public SoundOverrideFunction override;

   public JsonSound() {
   }

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonSound parent) throws IOException {
      if (this.condition == SoundCondition.ALWAYS && parent.condition != SoundCondition.ALWAYS) {
         this.condition = parent.condition;
      }

      if (this.volume == FloatData.NULL && parent.volume != FloatData.NULL) {
         this.volume = parent.volume;
      }

      if (this.pitch == FloatData.NULL && parent.pitch != FloatData.NULL) {
         this.pitch = parent.pitch;
      }

      if (this.loop == null && parent.loop != null) {
         this.loop = parent.loop;
      }

      if (this.scale == null && parent.scale != null) {
         this.scale = parent.scale;
      }

      if (this.isStatic == null && parent.isStatic != null) {
         this.isStatic = parent.isStatic;
      }

      if (this.delay == null && parent.delay != null) {
         this.delay = parent.delay;
      }

      if (this.fadeIn == null && parent.fadeIn != null) {
         this.fadeIn = parent.fadeIn;
      }

      if (this.fadeOut == null && parent.fadeOut != null) {
         this.fadeOut = parent.fadeOut;
      }

      if (this.overridePath == null && parent.overridePath != null) {
         this.overridePath = parent.overridePath;
      }
   }

   @Override
   public void init(IResourceManager manager) throws IOException {
      if (StringUtils.isNullOrEmpty(this.sound)) {
         throw new IOException(String.format("Sound event can't have no sound path!"));
      }

      if (this.loop == null) {
         this.loop = false;
      }

      if (this.scale == null) {
         this.scale = true;
      }

      if (this.isStatic == null) {
         this.isStatic = false;
      }

      if (this.delay == null) {
         this.delay = 0;
      }

      if (this.fadeIn == null) {
         this.fadeIn = 0;
      }

      if (this.fadeOut == null) {
         this.fadeOut = 0;
      }

      if (this.overridePath != null) {
         this.override = SoundOverrideFunction.READER.read(manager, new ResourceLocation(this.overridePath));
      }
   }

   public static class Adapter extends JsonTypeDeserializer<JsonSound> {
      public Adapter() {
      }

      public JsonSound deserialize(JsonReader in) throws IOException {
         JsonSound sound = new JsonSound();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  sound.parent = in.nextString();
                  continue;
               }

               if (name.equals("sound") && in.peek() == JsonToken.STRING) {
                  sound.sound = in.nextString();
                  continue;
               }

               if (name.equals("override") && in.peek() == JsonToken.STRING) {
                  sound.overridePath = in.nextString();
                  continue;
               }

               if (name.equals("condition")) {
                  sound.condition = SoundCondition.read(in);
                  continue;
               }

               if (name.equals("volume")) {
                  sound.volume = FloatData.read(in);
                  continue;
               }

               if (name.equals("pitch")) {
                  sound.pitch = FloatData.read(in);
                  continue;
               }

               if (name.equals("loop") && in.peek() == JsonToken.BOOLEAN) {
                  sound.loop = in.nextBoolean();
                  continue;
               }

               if (name.equals("scale") && in.peek() == JsonToken.BOOLEAN) {
                  sound.scale = in.nextBoolean();
                  continue;
               }

               if (name.equals("isStatic") && in.peek() == JsonToken.BOOLEAN) {
                  sound.isStatic = in.nextBoolean();
                  continue;
               }

               if (name.equals("delay") && in.peek() == JsonToken.NUMBER) {
                  sound.delay = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("fadeIn") && in.peek() == JsonToken.NUMBER) {
                  sound.fadeIn = (int)in.nextDouble();
                  continue;
               }

               if (name.equals("fadeOut") && in.peek() == JsonToken.NUMBER) {
                  sound.fadeOut = (int)in.nextDouble();
                  continue;
               }
            }

            in.skipValue();
         }

         in.endObject();
         return sound;
      }
   }
}
