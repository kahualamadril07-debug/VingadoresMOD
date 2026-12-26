// Port fiel do original 1.7.10 (Fase 6g) - propriedade de cor (cor + leitura JSON).
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CachedColor;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractRenderPropColor extends HeroRenderProp {
   public CachedColor color = new CachedColor();

   public AbstractRenderPropColor() {
   }

   public static Vec3 get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, Vec3 defColor) {
      return get(iter, entity, c, t -> t.color.toVector(), defColor);
   }

   public static int get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, int defColor) {
      return get(iter, entity, c, t -> t.color.getHex(), defColor);
   }

   public static float[] get(HeroIteration iter, Entity entity, Class<? extends AbstractRenderPropColor> c, float[] defColor) {
      return get(iter, entity, c, t -> t.color.getRGB(), defColor);
   }

   public abstract static class Effect<T extends AbstractRenderPropColor> extends AbstractHeroEffectProp<T> {

      public Effect() {
      }

      public Vec3 getColor() {
         return this.prop.color.toVector();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("color")) {
            this.prop.color.set(JsonHelper.readInt(in, -1));
         } else {
            in.skipValue();
         }
      }
   }
}
