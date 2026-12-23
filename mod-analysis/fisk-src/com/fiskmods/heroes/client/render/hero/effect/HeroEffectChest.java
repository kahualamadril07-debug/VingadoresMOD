package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.opengl.GL11;

public class HeroEffectChest extends HeroEffectJson {
   protected float extrude = 0.0F;
   protected float yOffset = 0.0F;
   protected ShapeRenderer[] base;
   protected ShapeRenderer[] overlay;
   protected BodyPart anchor = BodyPart.BODY;

   public HeroEffectChest() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass != 1 || this.renderer.getDefaultTexture(1) != null;
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, pass, scale);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, EntityPlayer player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, pass, 0.0625F);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, int pass, float scale) {
      if (this.base != null && this.overlay != null && this.conditionals.evaluate(entity)) {
         ModelRenderer r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, anim -> {
            int glint = pass == 2 ? 1 : 0;
            float s = 1.1F;
            this.pushTexture();
            this.bindDefaultTexture(pass);
            GL11.glPushMatrix();
            GL11.glEnable(2884);
            r.func_78794_c(scale);
            this.base[glint].render(scale);
            GL11.glTranslatef(r.field_82906_o, r.field_82908_p, r.field_82907_q);
            GL11.glTranslatef(r.field_78800_c * scale, r.field_78797_d * scale, r.field_78798_e * scale);
            GL11.glScalef(s, s, s);
            GL11.glTranslatef(-r.field_82906_o, -r.field_82908_p, -r.field_82907_q);
            GL11.glTranslatef(-r.field_78800_c * scale, -r.field_78797_d * scale, -r.field_78798_e * scale);
            GL11.glTranslatef(0.0F, -0.5F * scale, 0.0F);
            this.overlay[glint].render(scale);
            GL11.glDisable(2884);
            GL11.glPopMatrix();
            this.popTexture();
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("extrude") && next == JsonToken.NUMBER) {
         this.extrude = (float)in.nextDouble();
      } else if (name.equals("offset") && next == JsonToken.NUMBER) {
         this.yOffset = (float)in.nextDouble();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else {
         in.skipValue();
      }
   }

   @Override
   public void init(JsonHeroRenderer json) {
      super.init(json);
      if (this.extrude != 0.0F) {
         this.base = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};
         this.overlay = new ShapeRenderer[]{new ShapeRenderer(64, 64), new ShapeRenderer(64, 64)};

         for (int glint = 0; glint < 2; glint++) {
            float x = 0.0F;
            float y = this.yOffset;
            float defTexWidth = 6.0F;
            float defTexX = 20.0F + (8.0F - defTexWidth) / 2.0F;
            float defTexY = y + (glint == 1 ? 4 : 20);
            float texHeight = 2.0F;

            for (int layer = 0; layer < 2; layer++) {
               ShapeRenderer renderer = new ShapeRenderer[]{this.base[glint], this.overlay[glint]}[layer];
               float texY = defTexY;
               float texX = defTexX;
               float texWidth = defTexWidth;
               y = this.yOffset;
               if (layer == 1) {
                  texY += 16.0F;
               }

               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F - this.extrude, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.build();
               texX = defTexX;
               texWidth = defTexWidth;
               y += 2.0F;
               texY += 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = -(texWidth + defTexWidth) / 2.0F;
               texX = 20.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F - this.extrude, texWidth + texX, texY);
               renderer.build();
               texWidth = 4.0F - defTexWidth / 2.0F;
               x = (texWidth + defTexWidth) / 2.0F;
               texX = 28.0F - (8.0F - defTexWidth) / 2.0F;
               renderer.startBuildingQuads();
               renderer.addVertex(texWidth / 2.0F + x, y, -2.0F, texWidth + texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, y, -2.0F - this.extrude, texX, texY);
               renderer.addVertex(-texWidth / 2.0F + x, texHeight + y, -2.0F, texX, texHeight + texY);
               renderer.addVertex(texWidth / 2.0F + x, texHeight + y, -2.0F, texWidth + texX, texHeight + texY);
               renderer.build();
            }
         }
      }
   }

   public float getExtrude() {
      return this.extrude;
   }

   public float getYOffset() {
      return this.yOffset;
   }
}
