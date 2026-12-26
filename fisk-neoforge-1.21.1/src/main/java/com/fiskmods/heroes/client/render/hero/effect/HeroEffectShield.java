// Port fiel do original 1.7.10 (Fase 6j) - escudo retraivel (Capitao America).
// NOTA (1.21.1): estado GL (cull 2884/depthMask/cor) direto como no original;
// transforms viram PoseStack; rotacoes do JSON sao em graus (glRotatef).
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
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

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
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, false, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, true, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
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
               ModelPart r = this.anchor.getPart(model);
               model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                  pose.pushPose();
                  this.translateToPart(pose, r);
                  pose.pushPose();
                  pose.translate(-FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale);
                  this.rotateDegrees(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                  this.getModel().render(pose, consumer, mult, this.curve[0], this.curve[1]);
                  pose.popPose();
                  pose.pushPose();
                  pose.translate(FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale);
                  this.rotateDegrees(pose, 180.0F, 0.0F, 0.0F);
                  this.rotateDegrees(pose, this.rotation[0], -this.rotation[1], this.rotation[2]);
                  this.getModel().render(pose, consumer, mult, this.curve[0], this.curve[1]);
                  pose.popPose();
                  pose.popPose();
               });
            } else {
               if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
                  ModelPart r = this.anchor.getPart(model);
                  model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                     pose.pushPose();
                     this.translateToPart(pose, r);
                     pose.translate(-FiskMath.lerp(2.9F, this.offset[0], f) * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale);
                     this.rotateDegrees(pose, this.rotation[0] * f, this.rotation[1] * f, this.rotation[2] * f);
                     this.getModel().render(pose, consumer, mult, this.curve[0], this.curve[1]);
                     pose.popPose();
                  });
               }

               if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
                  ModelPart r = this.anchor.opposite().getPart(model);
                  model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                     pose.pushPose();
                     this.translateToPart(pose, r);
                     pose.translate(-2.9F * (1.0F - f) * scale, 0.0F, 0.0F);
                     this.rotateDegrees(pose, 0.0F, 180.0F, 0.0F);
                     pose.translate(-this.offset[0] * f * scale, FiskMath.lerp(5.0F, this.offset[1], f) * scale, this.offset[2] * f * scale);
                     this.rotateDegrees(pose, this.rotation[0] * f, this.rotation[1] * f, this.rotation[2] * f);
                     this.getModel().render(pose, consumer, mult, this.curve[0], this.curve[1]);
                     pose.popPose();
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

   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
   }

   private void rotateDegrees(com.mojang.blaze3d.vertex.PoseStack pose, float x, float y, float z) {
      // fiel: glRotatef do original era em graus (ordem X, Y, Z como no original)
      pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(x)));
      pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(y)));
      pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(z)));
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
            this.curve = JsonHelper.readArray(in, new float[2], v -> Math.toRadians(v));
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
