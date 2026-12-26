// Port fiel do original 1.7.10 (Fase 6e) - efeito de animacao bipede disparado por dados.
// NOTA (1.21.1): o BIPED do port le sobre ModelBipedMultiLayer (F6a).
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.animation.fsk.AnimationType;
import com.fiskmods.heroes.client.animation.fsk.FskAnimation;
import com.fiskmods.heroes.client.animation.fsk.IAnimation;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatDataArray;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

public class HeroEffectAnimation extends HeroEffectJson {
   private IAnimation<ModelBipedMultiLayer> animation;
   protected FloatDataArray dataArray = FloatDataArray.EMPTY;

   public HeroEffectAnimation() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return false;
   }

   public void animate(ModelBipedMultiLayer model, Entity entity) {
      if (this.animation != null) {
         float[] afloat = this.dataArray.get(entity, 0.0F);

         for (float f : afloat) {
            if (f != 0.0F) {
               this.animation.prime(afloat).apply(model);
               break;
            }
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("data")) {
         this.dataArray = FloatDataArray.read(in);
      } else if (name.equals("animation") && next == JsonToken.STRING) {
         this.animation = FskAnimation.read(Minecraft.getInstance().getResourceManager(), ResourceLocation.parse(in.nextString()), AnimationType.BIPED);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      if (this.animation != null) {
         this.animation.setup(null);
      }
   }
}
