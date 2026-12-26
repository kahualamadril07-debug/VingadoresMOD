// Port fiel do original 1.7.10 (Fases 6j/6k) - simbolo de magia (shape de linhas) na mao.
// NOTA (1.21.1): field_74320_O==0 (1a pessoa) vira
// options.getCameraType().isFirstPerson(); o desenho do formato usa
// BufferBuilder LINES com cor explicita (ver IShapeFormat).
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.shape.JsonShape;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class HeroEffectSpell extends HeroEffectJson {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected boolean mirror;
   protected float scale;
   protected int color;
   protected BodyPart anchor = BodyPart.RIGHT_ARM;
   protected FloatData data = FloatData.NULL;
   protected JsonShape shape;

   public HeroEffectSpell() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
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
      if (this.shape != null && this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 0.0F);
         if (mult > 0.0F) {
            boolean flag = GL11.glGetBoolean(2884);
            float f = 0.0F;
            GL11.glDisable(3553);
            GL11.glDisable(2884);
            GL11.glBlendFunc(770, 32772);
            SHRenderHelper.setGlColor(SHRenderHelper.getColorFromHex(this.color));
            if (this.mc.options.getCameraType().isFirstPerson() && FiskHeroes.proxy.isClientPlayer(entity)) {
               f = GL11.glGetFloat(2849);
               GL11.glLineWidth(4.0F);
            }

            if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
               ModelPart r = this.anchor.getPart(model);
               model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                  pose.pushPose();
                  this.translateToPart(pose, r);
                  pose.translate(this.offset[0] * scale, (5.0F + this.offset[1]) * scale, this.offset[2] * scale);
                  this.rotateDegrees(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                  this.renderSpell(entity, mult, pose);
                  pose.popPose();
               });
            }

            if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
               ModelPart r = this.anchor.opposite().getPart(model);
               model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                  pose.pushPose();
                  this.translateToPart(pose, r);
                  pose.translate(-this.offset[0] * scale, (5.0F + this.offset[1]) * scale, this.offset[2] * scale);
                  pose.scale(-1.0F, 1.0F, 1.0F);
                  this.rotateDegrees(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                  this.renderSpell(entity, mult, pose);
                  pose.popPose();
               });
            }

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3553);
            if (!flag) {
               GL11.glDisable(2884);
            }

            if (f > 0.0F) {
               GL11.glLineWidth(f);
            }
         }
      }
   }

   protected void renderSpell(Entity entity, float mult, com.mojang.blaze3d.vertex.PoseStack pose) {
      if (this.scale != 1.0F) {
         pose.scale(this.scale, this.scale, this.scale);
      }

      this.shape.dataFormat.format.render(
         this.shape,
         entity,
         FiskMath.curve(mult),
         entity.tickCount + FiskHeroes.proxy.getRenderTick(),
         pose,
         SHRenderHelper.getColorFromHex(this.color),
         1.0F
      );
   }

   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
   }

   private void rotateDegrees(com.mojang.blaze3d.vertex.PoseStack pose, float x, float y, float z) {
      // fiel: glRotatef do original era em graus
      pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(x)));
      pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(y)));
      pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(z)));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else if (name.equals("shape") && next == JsonToken.STRING) {
         this.shape = JsonShape.READER.read(this.mc.getResourceManager(), net.minecraft.resources.ResourceLocation.parse(in.nextString()));
      } else if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("scale") && next == JsonToken.NUMBER) {
         this.scale = (float)in.nextDouble();
      } else if (name.equals("color")) {
         this.color = JsonHelper.readInt(in, 0);
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.RIGHT_ARM);
      } else {
         in.skipValue();
      }
   }
}
