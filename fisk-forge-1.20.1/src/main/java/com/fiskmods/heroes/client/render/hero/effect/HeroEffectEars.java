package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectEars extends HeroEffectJson {
   protected float angle = 0.0F;
   protected float inset = 0.0F;
   protected BodyPart anchor = BodyPart.HEAD;
   protected ShapeRenderer[] rightEar;
   protected ShapeRenderer[] leftEar;

   public HeroEffectEars() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass != 1 || this.renderer.getDefaultTexture(pass) != null;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, pass, scale);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, pass, 0.0625F);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, int pass, float scale) {
      if (this.rightEar != null && this.leftEar != null && this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            int glint = pass == 2 ? 1 : 0;
            this.pushTexture();
            this.bindDefaultTexture(pass);
            GL11.glPushMatrix();
            r.postRender(scale);
            GL11.glPushMatrix();
            GL11.glTranslatef(-0.251F + this.inset, -0.5F, -0.25F);
            GL11.glRotatef(-this.angle, 0.0F, 1.0F, 0.0F);
            this.rightEar[glint].render(scale);
            GL11.glPopMatrix();
            GL11.glTranslatef(0.251F - this.inset, -0.5F, -0.25F);
            GL11.glRotatef(this.angle, 0.0F, 1.0F, 0.0F);
            this.leftEar[glint].render(scale);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("angle") && next == JsonToken.NUMBER) {
         this.angle = (float)in.nextDouble();
      } else if (name.equals("inset") && next == JsonToken.NUMBER) {
         this.inset = (float)in.nextDouble();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.HEAD);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      this.rightEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
      this.leftEar = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

      for (int glint = 0; glint < 2; glint++) {
         int texXR = 24;
         int texYR = 0;
         int texXL = 32;
         int texYL = 0;
         if (glint == 1) {
            texXR = 32;
            texYR = 8;
            texXL = 48;
            texYL = 8;
         }

         this.rightEar[glint].startBuildingQuads();
         this.rightEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXR, texYR);
         this.rightEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXR, texYR + 8);
         this.rightEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXR + 8, texYR + 8);
         this.rightEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXR + 8, texYR);
         this.rightEar[glint].build();
         this.leftEar[glint].startBuildingQuads();
         this.leftEar[glint].addVertex(0.0F, 8.0F, 0.0F, texXL, texYL + 8);
         this.leftEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXL + 8, texYL + 8);
         this.leftEar[glint].addVertex(0.0F, 0.0F, 8.0F, texXL + 8, texYL);
         this.leftEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXL, texYL);
         this.leftEar[glint].build();
      }
   }
}
