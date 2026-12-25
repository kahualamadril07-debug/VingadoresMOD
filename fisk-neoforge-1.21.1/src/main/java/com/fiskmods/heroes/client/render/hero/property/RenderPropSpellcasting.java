package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

/** Port fiel integral de RenderPropSpellcasting (1.7.10): cores de magia por feitiço. */
public class RenderPropSpellcasting extends HeroRenderProp {
   public CachedColor colorGeneric = new CachedColor(true);
   public CachedColor colorEarthCrack = new CachedColor(true);
   public CachedColor colorAtmosphere = new CachedColor(true);
   public CachedColor colorWhip = new CachedColor(true);

   public RenderPropSpellcasting() {
   }

   public static class Effect {
      public RenderPropSpellcasting prop;

      public Effect() {
         this.prop = new RenderPropSpellcasting();
      }

      public HeroRenderProp create() {
         return new RenderPropSpellcasting();
      }

      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("colorGeneric")) {
            this.prop.colorGeneric.set(JsonHelper.readInt(in, -1));
         } else if (name.equals("colorEarthCrack")) {
            this.prop.colorEarthCrack.set(JsonHelper.readInt(in, -1));
         } else if (name.equals("colorAtmosphere")) {
            this.prop.colorAtmosphere.set(JsonHelper.readInt(in, -1));
         } else if (name.equals("colorWhip")) {
            this.prop.colorWhip.set(JsonHelper.readInt(in, -1));
         } else {
            in.skipValue();
         }
      }
   }
}
