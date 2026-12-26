// Port fiel do original 1.7.10 (Fase 6g, substitui o stub da F4) - cores de magia por feitiço.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class RenderPropSpellcasting extends HeroRenderProp {
   @Accessor.Desc("The generic spell color for this suit, used for things like UI elements.")
   public CachedColor colorGeneric = new CachedColor(true);
   @Accessor.Desc("The color to use for the earth crack spell when wearing this suit.")
   public CachedColor colorEarthCrack = new CachedColor(true);
   @Accessor.Desc("The color to use for the atmospheric spell when wearing this suit.")
   public CachedColor colorAtmosphere = new CachedColor(true);
   @Accessor.Desc("The color to use for the whip spell when wearing this suit.")
   public CachedColor colorWhip = new CachedColor(true);

   public RenderPropSpellcasting() {
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropSpellcasting> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropSpellcasting();
      }

      @Override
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
