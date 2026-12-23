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

public class HeroEffectAntennae extends HeroEffectJson {
   protected float angle = 0.0F;
   protected float offset = 0.0F;
   protected int segments = 8;
   protected BodyPart anchor = BodyPart.HEAD;
   protected ShapeRenderer[] antennae;

   public HeroEffectAntennae() {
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
      if (this.antennae != null && this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            this.pushTexture();
            this.bindDefaultTexture(pass);
            GL11.glPushMatrix();
            r.postRender(scale);
            GL11.glTranslatef(-0.25F, -0.5F, -this.offset);
            this.antennae[0].render(scale);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("angle") && next == JsonToken.NUMBER) {
         this.angle = (float)in.nextDouble();
      } else if (name.equals("offset") && next == JsonToken.NUMBER) {
         this.offset = (float)in.nextDouble();
      } else if (name.equals("segments") && next == JsonToken.NUMBER) {
         this.segments = (int)in.nextDouble();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.HEAD);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      float a = (float)Math.toRadians(this.angle / this.segments);
      float f = 8.0F / this.segments;
      this.antennae = new ShapeRenderer[this.segments];

      for (int i = 0; i < this.segments; i++) {
         int texX = 56;
         float texY = 8.0F - f * i;
         this.antennae[i] = new ShapeRenderer(64, 64);
         this.antennae[i].startBuildingQuads();
         this.antennae[i].addVertex(8.0F, -f, 0.0F, texX, texY - f);
         this.antennae[i].addVertex(8.0F, 0.0F, 0.0F, texX, texY);
         this.antennae[i].addVertex(0.0F, 0.0F, 0.0F, texX + 8, texY);
         this.antennae[i].addVertex(0.0F, -f, 0.0F, texX + 8, texY - f);
         this.antennae[i].build();
         this.antennae[i].rotateAngleX = a;
         if (i > 0) {
            this.antennae[i].rotationPointY = -f;
            this.antennae[i - 1].addChild(this.antennae[i]);
         }
      }
   }
}
