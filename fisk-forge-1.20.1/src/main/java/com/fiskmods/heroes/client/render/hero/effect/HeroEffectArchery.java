package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.level.entity.Entity;

public class HeroEffectArchery extends HeroEffectJson {
   public final MultiTexture textureArrow = MultiTexture.empty();
   public final MultiTexture textureQuiver = MultiTexture.empty();

   public HeroEffectArchery() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return false;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("textureArrow")) {
         this.textureArrow.set(MultiTexture.read(in));
      } else if (name.equals("textureQuiver")) {
         this.textureQuiver.set(MultiTexture.read(in));
      } else {
         in.skipValue();
      }
   }
}
