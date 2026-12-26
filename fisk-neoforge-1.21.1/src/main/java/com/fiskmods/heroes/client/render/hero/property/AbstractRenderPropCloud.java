// Port fiel do original 1.7.10 (Fase 6g) - propriedade de nuvem de particulas (holder).
// NOTA (1.21.1): JsonCloud segue o stub tipado do lote json/cloud.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.CloudHolder;
import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.json.cloud.JsonCloud;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;

public abstract class AbstractRenderPropCloud extends HeroRenderProp {
   protected CloudHolder cloudHolder;

   public AbstractRenderPropCloud() {
   }

   @Accessor.ParamNames("cloud")
   @Accessor.ParamDescs("The particle cloud resource object")
   @Accessor.Desc("Sets the particle cloud to emit when moving.")
   public HeroRenderProp setCloud(CloudHolder obj) {
      this.cloudHolder = obj;
      return this;
   }

   JsonCloud getCloud() {
      return this.cloudHolder != null ? HolderAccess.get(this.cloudHolder) : null;
   }

   public abstract static class Effect<T extends AbstractRenderPropCloud> extends AbstractHeroEffectProp<T> {

      public Effect() {
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("particles") && next == JsonToken.STRING) {
            this.prop.cloudHolder = new CloudHolder(in.nextString());
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.cloudHolder != null) {
            HolderAccess.load(this.prop.cloudHolder, manager);
         }
      }
   }
}
