// Port fiel do original 1.7.10 (Fase 6i) - antenas segmentadas de ShapeRenderer na cabeca.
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
      if (this.antennae != null && this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            this.pushTexture();
            this.bindDefaultTexture(pass);
            pose.pushPose();
            this.translateToPart(pose, r);
            pose.translate(-0.25F, -0.5F, -this.offset);
            this.antennae[0].render(pose, consumer, scale, 0.0F, 0.0F, 1.0F, 1.0F);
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
