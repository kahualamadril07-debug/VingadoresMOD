package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.item.ModelRetractableShield;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.client.compat.GL11;

public class HeroEffectShield extends HeroEffectJson {
   protected static final ModelRetractableShield MODEL = new ModelRetractableShield(2, 6, 2);
   protected static final ModelRetractableShield MODEL_LARGE = new ModelRetractableShield(3, 11, 6);
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected float[] curve = new float[2];
   protected float opacity = 1.0F;
   protected boolean mirror;
   protected boolean large;
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.RIGHT_ARM;
   protected FloatData data = FloatData.NULL;

   public HeroEffectShield() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass);
   }

   @Override
   public void postRenderBody(ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false);
   }

   @Override
   public void postRenderArm(ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass) {
      if (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, true);
      }
   }

   protected void render(ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 0.0F);
         float f = Math.min(mult * 5.0F, 1.0F);
         if (f > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            GL11.glEnable(2884);
            if (this.opacity < 1.0F) {
               GL11.glDepthMask(false);
               GL11.glColor4f(1.0F, 1.0F, 1.0F, this.opacity);
            }

            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            if (!hand && this.mirror && this.anchor == this.anchor.opposite()) {
               ModelRenderer r = this.anchor.getPart(model);
               model.renderParts(
                  entity,
                  r,
                  scale,
                  anim -> {
                     GL11.glPushMatrix();
                     r.postRender(scale);
                     GL11.glPushMatrix();
                     GL11.glTranslatef(
                        -FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale
                     );
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                     this.getModel().render(mult, this.curve[0], this.curve[1], scale);
                     GL11.glPopMatrix();
                     GL11.glPushMatrix();
                     GL11.glTranslatef(
                        FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale
                     );
                     GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                     GL11.glRotatef(this.rotation[0], 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(-this.rotation[1], 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2], 0.0F, 0.0F, 1.0F);
                     this.getModel().render(mult, this.curve[0], this.curve[1], scale);
                     GL11.glPopMatrix();
                     GL11.glPopMatrix();
                  }
               );
            } else {
               if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
                  ModelRenderer r = this.anchor.getPart(model);
                  model.renderParts(
                     entity,
                     r,
                     scale,
                     anim -> {
                        GL11.glPushMatrix();
                        r.postRender(scale);
                        GL11.glTranslatef(
                           -FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale
                        );
                        GL11.glRotatef(this.rotation[0] * f, 1.0F, 0.0F, 0.0F);
                        GL11.glRotatef(this.rotation[1] * f, 0.0F, 1.0F, 0.0F);
                        GL11.glRotatef(this.rotation[2] * f, 0.0F, 0.0F, 1.0F);
                        this.getModel().render(mult, this.curve[0], this.curve[1], scale);
                        GL11.glPopMatrix();
                     }
                  );
               }

               if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
                  ModelRenderer r = this.anchor.opposite().getPart(model);
                  model.renderParts(entity, r, scale, anim -> {
                     GL11.glPushMatrix();
                     r.postRender(scale);
                     GL11.glTranslatef(-2.9F * (1.0F - f) * scale, 0.0F, 0.0F);
                     GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
                     GL11.glTranslatef(-this.offset[0] * f * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale);
                     GL11.glRotatef(this.rotation[0] * f, 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(this.rotation[1] * f, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(this.rotation[2] * f, 0.0F, 0.0F, 1.0F);
                     this.getModel().render(mult, this.curve[0], this.curve[1], scale);
                     GL11.glPopMatrix();
                  });
               }
            }

            this.popTexture();
            if (this.opacity < 1.0F) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
               GL11.glDepthMask(true);
            }

            if (!flag) {
               GL11.glDisable(2884);
            }
         }
      }
   }

   protected ModelRetractableShield getModel() {
      return this.large ? MODEL_LARGE : MODEL;
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("large") && next == JsonToken.BOOLEAN) {
         this.large = in.nextBoolean();
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else if (next == JsonToken.BEGIN_ARRAY) {
         if (name.equals("offset")) {
            this.offset = JsonHelper.readArray3f(in);
         } else if (name.equals("rotation")) {
            this.rotation = JsonHelper.readArray3f(in);
         } else if (name.equals("curve")) {
            this.curve = JsonHelper.readArray(in, new float[2], f -> (float)Math.toRadians(f.floatValue()));
         } else {
            in.skipValue();
         }
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.RIGHT_ARM);
      } else {
         in.skipValue();
      }
   }
}
