// Port fiel do original 1.7.10 (Fase 6g) - propriedade de cadeia de telecinese (anchor/offset de nuvem).
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.AnchorHolder;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;

public class RenderPropTelekinesisChain extends AbstractRenderPropCloud {
   public final AnchorHolder anchor = new AnchorHolder((BodyPart)null);
   private float[] offset = new float[3];
   private float[] firstPerson;

   public RenderPropTelekinesisChain() {
   }

   public HeroRenderProp setOffset(float x, float y, float z) {
      this.offset[0] = x;
      this.offset[1] = y;
      this.offset[2] = z;
      return this;
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs(
      {"The X-coordinate to offset this effect by", "The Y-coordinate to offset this effect by", "The Z-coordinate to offset this effect by"}
   )
   @Accessor.Desc("Sets the first-person offset of this effect relative to its anchor point to the specified amount in pixels.")
   public HeroRenderProp setFirstPerson(float x, float y, float z) {
      if (this.firstPerson == null) {
         this.firstPerson = new float[3];
      }

      this.firstPerson[0] = x;
      this.firstPerson[1] = y;
      this.firstPerson[2] = z;
      return this;
   }

   float[] getOffset(boolean isFirstPerson) {
      return isFirstPerson && this.firstPerson != null ? this.firstPerson : this.offset;
   }

   public static class Effect extends AbstractRenderPropCloud.Effect<RenderPropTelekinesisChain> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropTelekinesisChain();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
            this.prop.offset = JsonHelper.readArray3f(in);
         } else if (name.equals("firstPerson") && next == JsonToken.BEGIN_ARRAY) {
            this.prop.firstPerson = JsonHelper.readArray3f(in);
         } else if (name.equals("anchor") && next == JsonToken.STRING) {
            this.prop.anchor.set(in.nextString());
         } else {
            super.read(in, name, next);
         }
      }
   }
}
