// Port fiel do original 1.7.10 (Fase 6d) - propriedade de opacidade por camada de render (invisibilidade).
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.mapper.Accessor;
import com.fiskmods.heroes.pack.accessor.entity.JSEntity;
import com.fiskmods.heroes.util.FiskMath;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;

public class RenderPropOpacity extends HeroRenderProp {
   private BiFunction<Entity, String, Number> opacityFunc = (t, u) -> 1;

   public RenderPropOpacity() {
   }

   @Accessor.ParamType("function(JSEntity, String): returns Double")
   @Accessor.ParamNames("func")
   public HeroRenderProp setOpacity(BiFunction<JSEntity, String, Double> func) {
      this.assertInit("setOpacity");
      this.opacityFunc = (entity, renderLayer) -> func.apply(JSEntity.wrap(entity), renderLayer);
      return this;
   }

   float getOpacity(Entity entity, String renderLayer) {
      return this.opacityFunc.apply(entity, renderLayer).floatValue();
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropOpacity> {
      private float opacityMin = 0.0F;
      private float opacityMax = 1.0F;
      private FloatData data = FloatData.NULL;

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropOpacity();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("opacityMin") && next == JsonToken.NUMBER) {
            this.opacityMin = (float)in.nextDouble();
         } else if (name.equals("opacityMax") && next == JsonToken.NUMBER) {
            this.opacityMax = (float)in.nextDouble();
         } else if (name.equals("data")) {
            this.data = FloatData.read(in);
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         this.prop.opacityFunc = (entity, renderLayer) -> (double)FiskMath.lerp(this.opacityMax, this.opacityMin, this.data.get(entity, 1.0F));
      }
   }
}
