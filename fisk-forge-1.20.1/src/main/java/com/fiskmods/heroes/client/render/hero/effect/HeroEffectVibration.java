package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectVibration extends HeroEffectJson {
   public HeroEffectVibration() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return HeroRenderer.Pass.isTexturePass(pass) && this.renderer.getDefaultTexture(pass) != null;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(entity, pass, f2, () -> model.renderBody(entity, pass, f, f1, f2, f3, f4, scale));
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      this.render(player, pass, player.ticksExisted + ClientRenderHandler.renderTick, () -> model.renderArm(player, pass, 0.0625F));
   }

   protected void render(Entity entity, int pass, float ticks, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         int q = 2;
         int layers = 10 * q;
         float smear = 0.03F / q;
         float spread = 0.075F;
         float a = 1.0F / layers;
         float t = 18.0F;
         if (pass == 1) {
            smear /= 2.0F;
            layers *= 3;
            a = (float)(a * 1.2);
         }

         this.pushTexture();
         this.bindDefaultTexture(pass);
         GL11.glDepthMask(false);
         SHRenderHelper.setAlpha(a);

         for (int i = 0; i < layers; i++) {
            double d = Math.sin((ticks - i * smear) * t) * spread;
            double d1 = Math.cos((ticks - i * smear) * t * 2.0F) * spread;
            GL11.glPushMatrix();
            GL11.glTranslated(pass == 1 ? d * 1.5 : d, 0.0, -d1 / 2.0);
            runnable.run();
            GL11.glPopMatrix();
         }

         SHRenderHelper.setAlpha(1.0F);
         GL11.glDepthMask(true);
         this.popTexture();
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      in.skipValue();
   }
}
