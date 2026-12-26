// Port fiel do original 1.7.10 (Fase 6c) - textura dupla (base + glow) dos modelos de heroi.
package com.fiskmods.heroes.client.pack.json.hero;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class MultiTexture {
   private String baseTexture;
   private String glowTexture;
   private boolean isModified;

   private MultiTexture(String base, String glow) {
      this.baseTexture = base;
      this.glowTexture = glow;
      this.isModified = true;
   }

   private MultiTexture() {
   }

   private MultiTexture(MultiTexture texture) {
      this.baseTexture = texture.baseTexture;
      this.glowTexture = texture.glowTexture;
      this.isModified = texture.isModified;
   }

   public void set(String base, String glow) {
      this.baseTexture = base;
      this.glowTexture = glow;
      this.isModified = true;
   }

   public void set(String base) {
      this.set(base, null);
   }

   public void set(MultiTexture texture) {
      this.set(texture.baseTexture, texture.glowTexture);
      this.isModified = texture.isModified;
   }

   public String get(int pass) {
      return pass == 1 ? this.glowTexture : this.baseTexture;
   }

   public boolean hasTexture(int pass) {
      if (pass == 4) {
         pass = 0;
      }

      return HeroRenderer.Pass.isTexturePass(pass) && this.get(pass) != null;
   }

   public boolean isModified() {
      return this.isModified;
   }

   public static MultiTexture read(JsonReader in) throws IOException {
      switch (in.peek()) {
         case STRING:
            return new MultiTexture(in.nextString(), null);
         case BEGIN_ARRAY:
            String base = null;
            String glow = null;
            int i = 0;
            in.beginArray();

            while (in.hasNext()) {
               if (++i == 1) {
                  base = readString(in);
               } else if (i == 2) {
                  glow = readString(in);
               } else {
                  in.skipValue();
               }
            }

            in.endArray();
            return new MultiTexture(base, glow);
         default:
            in.skipValue();
            return empty();
      }
   }

   private static String readString(JsonReader in) throws IOException {
      switch (in.peek()) {
         case STRING:
            String s = in.nextString();
            return "null".equals(s) ? null : s;
         case NULL:
            in.nextNull();
            return null;
         default:
            in.skipValue();
            return null;
      }
   }

   public static MultiTexture empty() {
      return new MultiTexture();
   }

   public static MultiTexture undefined() {
      return new MultiTexture("missingno", null);
   }

   public static MultiTexture copy(MultiTexture texture) {
      return new MultiTexture(texture);
   }
}
