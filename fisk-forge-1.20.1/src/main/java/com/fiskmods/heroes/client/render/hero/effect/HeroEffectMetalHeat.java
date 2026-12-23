package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectMetalHeat extends AbstractHeroEffectOverlay {
   protected String texture = "missingno";
   protected FloatData data = FloatData.NULL;

   public HeroEffectMetalHeat() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            this.bindTexture(entity, model.armorSlot, this.texture, 0);
            GL11.glDepthMask(false);
            GL11.glDepthFunc(514);
            GL11.glBlendFunc(770, 32772);
            GL11.glColor4f(1.0F, 0.75F, 0.5F, mult);
            runnable.run();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glDepthFunc(515);
            GL11.glDepthMask(true);
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture") && next == JsonToken.STRING) {
         this.texture = in.nextString();
         if ("null".equals(this.texture)) {
            this.texture = null;
         }
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         super.read(in, name, next);
      }
   }
}
