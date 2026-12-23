package com.fiskmods.heroes.client.pack.json.stitcher;

import com.fiskmods.heroes.client.pack.json.IJsonObject;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.JsonObjectReader;
import com.fiskmods.heroes.client.pack.json.JsonTypeDeserializer;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.google.gson.GsonBuilder;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.language.IResourceManager;

public class JsonTextureStitcher implements IJsonObject<JsonTextureStitcher> {
   public static final String MODEL_DIR = "textures/stitchers/";
   public static final GsonBuilder GSON_FACTORY = new GsonBuilder().registerTypeAdapter(JsonTextureStitcher.class, new JsonTextureStitcher.Adapter());
   public static final JsonObjectReader<JsonTextureStitcher> READER = new JsonObjectReader<>(
      JsonTextureStitcher.class, "texture stitcher", "textures/stitchers/", GSON_FACTORY
   );
   public String parent;
   public int[] dimensions;
   public List<StitcherEntry> entries = new ArrayList<>();

   public JsonTextureStitcher() {
   }

   @Override
   public String getParent() {
      return this.parent;
   }

   public void inherit(JsonTextureStitcher parent) throws IOException {
      if (this.dimensions == null) {
         this.dimensions = parent.dimensions;
      }

      if (!parent.entries.isEmpty()) {
         if (this.entries.isEmpty()) {
            this.entries = new ArrayList<>(parent.entries);
         } else {
            List<StitcherEntry> list = this.entries;
            this.entries = new ArrayList<>(parent.entries);
            this.entries.addAll(list);
         }
      }
   }

   @Override
   public void init(IResourceManager manager) throws IOException {
      if (this.dimensions == null) {
         this.dimensions = new int[]{64, 64};
      }

      if (this.entries.isEmpty()) {
         throw new IOException(String.format("Texture stitcher can't have no entries!"));
      }
   }

   public BufferedImage restitch(BufferedImage in) {
      BufferedImage out = new BufferedImage(this.dimensions[0], this.dimensions[1], 2);
      in = TextureHelper.createCopy(in, in.getWidth(), in.getHeight());
      int[] inData = ((DataBufferInt)in.getRaster().getDataBuffer()).getData();
      int[] outData = ((DataBufferInt)out.getRaster().getDataBuffer()).getData();

      for (StitcherEntry e : this.entries) {
         int minX = e.from[0];
         int maxX = minX + e.size[0];
         int minY = e.from[1];
         int maxY = minY + e.size[1];

         for (int x = minX; x < maxX; x++) {
            for (int y = minY; y < maxY; y++) {
               int[] pos = new int[]{x - minX, y - minY};
               int[] size = e.size;
               if (e.transform != null) {
                  size = new int[]{size[0], size[1]};
                  e.transform.accept(pos, size);
               }

               int i = (pos[0] + e.to[0]) % this.dimensions[0] + (pos[1] + e.to[1]) % this.dimensions[1] * this.dimensions[0];
               outData[i] = inData[x + y * in.getWidth()];
            }
         }
      }

      return out;
   }

   public static class Adapter extends JsonTypeDeserializer<JsonTextureStitcher> {
      public Adapter() {
      }

      public JsonTextureStitcher deserialize(JsonReader in) throws IOException {
         JsonTextureStitcher stitcher = new JsonTextureStitcher();
         in.beginObject();

         while (in.hasNext()) {
            if (in.peek() == JsonToken.NAME) {
               String name = in.nextName();
               if (name.equals("parent") && in.peek() == JsonToken.STRING) {
                  stitcher.parent = in.nextString();
                  continue;
               }

               if (name.equals("dimensions") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  stitcher.dimensions = JsonHelper.readArray(in, new int[2]);
                  continue;
               }

               if (name.equals("stitch") && in.peek() == JsonToken.BEGIN_ARRAY) {
                  in.beginArray();

                  while (in.hasNext()) {
                     if (in.peek() == JsonToken.BEGIN_OBJECT) {
                        StitcherEntry e = StitcherEntry.read(in);
                        if (e != null) {
                           stitcher.entries.add(e);
                        }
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
         return stitcher;
      }
   }
}
