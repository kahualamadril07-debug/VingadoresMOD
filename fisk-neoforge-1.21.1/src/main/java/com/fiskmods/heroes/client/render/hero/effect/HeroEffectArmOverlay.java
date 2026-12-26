// Port fiel do original 1.7.10 (Fase 6h) - overlay nos bracos com offset/rotacao escalados por data.
// NOTA (1.21.1): o GL imediato vira PoseStack/VertexConsumer (padrao Cape/Wingsuit);
// pivot/rotacao da peca zerados via campos da ModelPart (o render do 1.21.1
// ja transpõe o pivot), offset/rotacao/escala extras na PoseStack.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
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

public class HeroEffectArmOverlay extends HeroEffectJson {
   protected HeroEffectArmOverlay.RenderSide renderSide = HeroEffectArmOverlay.RenderSide.RIGHT;
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected MultiTexture texture = MultiTexture.undefined();
   protected FloatData data = FloatData.NULL;

   public HeroEffectArmOverlay() {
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
      this.render(model, player, stack, pass, 0.0625F, true, pose, consumer, packedLight, packedOverlay, color);
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if ((this.renderSide.hasRight() || !hand) && this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 1.0F);
         int i = pass == 2 ? 1 : 0;
         if (mult > 0.0F) {
            mult = FiskMath.curve(mult);
         }

         this.pushTexture();
         this.bindTexture(entity, model.armorSlot, this.texture, pass);
         if (this.renderSide.hasRight()) {
            this.renderParts(model, model.rightArm, model.rightArmL2[i], entity, scale, mult, -1, pose, consumer, packedLight, packedOverlay, color);
         }

         if (!hand && this.renderSide.hasLeft()) {
            this.renderParts(model, model.leftArm, model.leftArmL2[i], entity, scale, mult, 1, pose, consumer, packedLight, packedOverlay, color);
         }

         this.popTexture();
      }
   }

   protected void renderParts(
      ModelBipedMultiLayer model, ModelPart r, ModelPart l2, Entity entity, float scale, float mult, int mirrorX,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> this.render(model, r, l2, entity, scale, mult, mirrorX, pose, consumer, packedLight, packedOverlay, color));
   }

   protected void render(
      ModelBipedMultiLayer model, ModelPart r, ModelPart l2, Entity entity, float scale, float mult, int mirrorX,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      float[] rot = new float[]{r.xRot, r.yRot, r.zRot};
      pose.pushPose();
      r.xRot = 0.0F;
      r.yRot = 0.0F;
      r.zRot = 0.0F;
      ModelBipedMultiLayer.sync(r, l2);
      pose.translate(this.offset[0] * mult * scale * mirrorX, this.offset[1] * mult * scale, this.offset[2] * mult * scale);
      pose.mulPose(new Quaternionf().rotateZ(mult * this.rotation[2]));
      pose.mulPose(new Quaternionf().rotateY(mult * this.rotation[1]));
      pose.mulPose(new Quaternionf().rotateX(mult * this.rotation[0]));
      if (mult > 0.0F) {
         float s = 1.0F + mult * 0.01F;
         pose.translate(2.0F * scale * mirrorX, 4.0F * scale, 0.0F);
         pose.scale(s, s, s);
         pose.translate(-2.0F * scale * mirrorX, -4.0F * scale, 0.0F);
      }

      r.render(pose, consumer, packedLight, packedOverlay, color);
      l2.render(pose, consumer, packedLight, packedOverlay, color);
      pose.popPose();
      r.xRot = rot[0];
      r.yRot = rot[1];
      r.zRot = rot[2];
      ModelBipedMultiLayer.sync(r, l2);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("side") && next == JsonToken.STRING) {
         String s = in.nextString();
         this.renderSide = s.equals("BOTH")
            ? HeroEffectArmOverlay.RenderSide.BOTH
            : (s.equals("LEFT") ? HeroEffectArmOverlay.RenderSide.LEFT : HeroEffectArmOverlay.RenderSide.RIGHT);
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else {
         in.skipValue();
      }
   }

   private enum RenderSide {
      RIGHT,
      LEFT,
      BOTH;

      RenderSide() {
      }

      public boolean hasRight() {
         return this == RIGHT || this == BOTH;
      }

      public boolean hasLeft() {
         return this == LEFT || this == BOTH;
      }
   }
}
