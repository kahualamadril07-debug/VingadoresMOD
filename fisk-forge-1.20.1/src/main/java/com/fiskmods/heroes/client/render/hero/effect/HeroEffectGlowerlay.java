package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.Render;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.RenderPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectGlowerlay extends AbstractHeroEffectOverlay {
   protected Vec3 color = SHRenderHelper.WHITE;
   protected FloatData data = FloatData.NULL;

   public HeroEffectGlowerlay() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   protected void renderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5) {
      super.renderBody(model, entity, pass, f, f1, f2, f3, f4, f5);
      Render render = RenderManager.instance.getEntityRenderObject(entity);
      if (render instanceof RenderPlayer) {
         HumanoidModel biped = ((RenderPlayer)render).modelBipedMain;
         this.renderer.setupRenderLayers(biped, model.armorSlot);
         biped.render(entity, f, f1, f2, f3, f4, f5);
         biped.bipedHead.showModel = true;
         biped.bipedHeadwear.showModel = true;
         biped.bipedBody.showModel = true;
         biped.bipedRightArm.showModel = true;
         biped.bipedLeftArm.showModel = true;
         biped.bipedRightLeg.showModel = true;
         biped.bipedLeftLeg.showModel = true;
      }
   }

   @Override
   protected void renderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass, float scale) {
      super.renderArm(model, player, stack, iter, pass, scale);
      Render render = RenderManager.instance.getEntityRenderObject(player);
      if (render instanceof RenderPlayer) {
         ((RenderPlayer)render).modelBipedMain.bipedRightArm.render(scale);
      }
   }

   @Override
   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, Runnable runnable) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         if (mult > 0.0F) {
            this.bindDefaultTexture(0);
            GL11.glDepthMask(false);
            GL11.glDepthFunc(514);
            GL11.glDisable(3553);
            SHRenderHelper.setGlColor(this.color, mult);
            SHRenderHelper.setLighting(15728880);
            runnable.run();
            SHRenderHelper.resetLighting();
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glDepthFunc(515);
            GL11.glDepthMask(true);
         }
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("color")) {
         this.color = SHRenderHelper.getColorFromHex(JsonHelper.readInt(in, -1));
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         super.read(in, name, next);
      }
   }
}
