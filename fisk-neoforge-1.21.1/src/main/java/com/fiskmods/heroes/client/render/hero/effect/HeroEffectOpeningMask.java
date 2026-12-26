// Port fiel do original 1.7.10 (Fase 6j) - mascara que abre deslizando a camada da ancora (data 0→1).
// NOTA (1.21.1): rotacao/posicao zeradas via campos da ModelPart (como o
// original), transforms extras na PoseStack; render da peca + L2 sincronizada.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class HeroEffectOpeningMask extends HeroEffectJson {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.HEAD;
   protected FloatData data = FloatData.NULL;

   public HeroEffectOpeningMask() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return !HeroRenderer.Pass.isTexturePass(pass) || this.texture.hasTexture(pass);
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
            ModelPart l2 = this.anchor.getPartL2(model, pass);
            float[] rot = new float[]{r.xRot, r.yRot, r.zRot};
            float[] pos = new float[]{r.x, r.y, r.z};
            float mult = this.data.get(entity, 0.0F);
            float y = 1.0F - Mth.cos((float)(mult * Math.PI / 2.0));
            float x = Mth.sin((float)(mult * Math.PI / 2.0));
            float s = 1.0F + 0.002F * mult;
            this.pushTexture();
            this.bindTexture(entity, model.armorSlot, this.texture, pass);
            pose.pushPose();
            pose.translate(pos[0], pos[1], pos[2]);
            r.xRot = 0.0F;
            r.yRot = 0.0F;
            r.zRot = 0.0F;
            r.x = 0.0F;
            r.y = 0.0F;
            r.z = 0.0F;
            pose.translate(x * this.offset[0] * scale, y * this.offset[1] * scale, x * this.offset[2] * scale);
            pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(mult * this.rotation[2])));
            pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(mult * this.rotation[1])));
            pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(mult * this.rotation[0])));
            pose.scale(s, s, s);
            r.render(pose, consumer, packedLight, packedOverlay, color);
            if (l2 != null) {
               ModelBipedMultiLayer.sync(r, l2);
               l2.render(pose, consumer, packedLight, packedOverlay, color);
            }

            r.xRot = rot[0];
            r.yRot = rot[1];
            r.zRot = rot[2];
            r.x = pos[0];
            r.y = pos[1];
            r.z = pos[2];
            pose.popPose();
            this.popTexture();
            if (l2 != null) {
               ModelBipedMultiLayer.sync(r, l2);
            }
         });
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (next == JsonToken.BEGIN_ARRAY) {
         if (name.equals("translation") || name.equals("offset")) {
            this.offset = JsonHelper.readArray3f(in);
         } else if (name.equals("rotation")) {
            this.rotation = JsonHelper.readArray3f(in);
         } else {
            in.skipValue();
         }
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.HEAD);
      } else {
         in.skipValue();
      }
   }
}
