package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectOverlay extends HeroEffectJson {
   protected MultiTexture texture = MultiTexture.undefined();
   protected float opacity = 1.0F;
   protected FloatData data = FloatData.NULL;

   public HeroEffectOverlay() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, () -> model.renderBody(entity, pass, f, f1, f2, f3, f4, scale));
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      this.render(model, player, stack, pass, 0.0625F, () -> model.renderArm(player, pass, 0.0625F));
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            float alpha = this.opacity * mult;
            if (alpha < 1.0F) {
               GL11.glDepthMask(false);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha);
            }

            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            runnable.run();
            this.popTexture();
            if (alpha < 1.0F) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDepthMask(true);
            }
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         in.skipValue();
      }
   }
}
