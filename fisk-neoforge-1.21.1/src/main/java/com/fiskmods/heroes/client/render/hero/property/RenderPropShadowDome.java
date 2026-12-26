// Port fiel do original 1.7.10 (Fase 6g) - propriedade do dome de sombras (textura + forma).
// NOTA (1.21.1): JsonHelper.readArray(int[]) do original vira leitura via
// Integer[] generico do port, convertido p/ int[].
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class RenderPropShadowDome extends HeroRenderProp {
   public final MultiTexture texture = MultiTexture.empty();
   int[] shape = new int[]{36, 18};

   public RenderPropShadowDome() {
   }

   @Accessor.ParamNames({"x", "y"})
   @Accessor.ParamDescs({"The amount of polygon faces going around the horizontal axis", "The amount of polygon faces going around the vertical axis"})
   @Accessor.Desc("Sets the shape of the dome to be rendered.")
   public HeroRenderProp setShape(int x, int y) {
      this.shape[0] = x;
      this.shape[1] = y;
      return this;
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropShadowDome> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropShadowDome();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("texture")) {
            this.prop.texture.set(MultiTexture.read(in));
         } else if (name.equals("shape") && next == JsonToken.BEGIN_ARRAY) {
            Integer[] values = JsonHelper.readArray(in, new Integer[0], d -> (int)Math.round(d));
            int[] shape = new int[values.length];

            for (int i = 0; i < values.length; i++) {
               shape[i] = values[i];
            }

            this.prop.shape = shape;
         } else {
            in.skipValue();
         }
      }
   }
}
