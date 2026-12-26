// Port fiel do original 1.7.10 (Fase 6g) - emissores de particulas por ancora do modelo.
// NOTA (lote json/particles): o tick (ParticleEmitter via HolderAccess.get +
// orient/setup com Mocap/Matrix do 1.7) entra com o JsonParticles completo;
// holder/setParticles + Effect fieis desde ja.
package com.fiskmods.heroes.client.render.hero.property;

import com.fiskmods.heroes.client.pack.js.hero.HolderAccess;
import com.fiskmods.heroes.client.pack.js.hero.ParticleHolder;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.mapper.Accessor;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.server.packs.resources.ResourceManager;

public class RenderPropParticles extends HeroRenderProp {
   private ParticleHolder particleHolder;

   public RenderPropParticles() {
   }

   @Accessor.ParamNames("particles")
   @Accessor.ParamDescs("The particle emitter resource object")
   @Accessor.Desc("Sets the particle emitter to use.")
   public HeroRenderProp setParticles(ParticleHolder obj) {
      this.particleHolder = obj;
      return this;
   }

   public static class Effect extends AbstractHeroEffectProp<RenderPropParticles> {

      public Effect() {
      }

      @Override
      public HeroRenderProp create() {
         return new RenderPropParticles();
      }

      @Override
      public void read(JsonReader in, String name, JsonToken next) throws IOException {
         if (name.equals("particleType") && next == JsonToken.STRING) {
            this.prop.particleHolder = new ParticleHolder(in.nextString());
         } else {
            in.skipValue();
         }
      }

      @Override
      public void load(JsonHeroRenderer json, ResourceManager manager, TextureManager textureManager) throws IOException {
         super.load(json, manager, textureManager);
         if (this.prop.particleHolder != null) {
            HolderAccess.load(this.prop.particleHolder, manager);
         }
      }
   }
}
