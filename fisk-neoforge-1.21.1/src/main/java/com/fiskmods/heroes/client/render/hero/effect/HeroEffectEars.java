// Port fiel do original 1.7.10 (Fase 6i) - orelhas de ShapeRenderer na cabeca (glint = camada 2 da textura).
// NOTA (1.21.1): GL imediato vira PoseStack; render(scale) do ShapeRenderer
// vira render(pose, consumer, scale, 0,0,1,1) do port.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.JsonHeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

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
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.rightEar != null && this.leftEar != null && this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            int glint = pass == 2 ? 1 : 0;
            this.pushTexture();
            this.bindDefaultTexture(pass);
            pose.pushPose();
            this.translateToPart(pose, r);
            pose.pushPose();
            pose.translate(-0.251F + this.inset, -0.5F, -0.25F);
            pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(-this.angle)));
            this.rightEar[glint].render(pose, consumer, scale, 0.0F, 0.0F, 1.0F, 1.0F);
            pose.popPose();
            pose.translate(0.251F - this.inset, -0.5F, -0.25F);
            pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(this.angle)));
            this.leftEar[glint].render(pose, consumer, scale, 0.0F, 0.0F, 1.0F, 1.0F);
            pose.popPose();
            this.popTexture();
         });
      }
   }

   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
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
         this.leftEar[glint].addVertex(0.0F, 8.0F, 8.0F, texXL + 8, texYL);
         this.leftEar[glint].addVertex(0.0F, 0.0F, 0.0F, texXL, texYL);
         this.leftEar[glint].build();
      }
   }
}
