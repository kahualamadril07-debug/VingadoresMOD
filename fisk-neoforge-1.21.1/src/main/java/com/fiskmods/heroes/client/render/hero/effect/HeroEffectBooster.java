// Port fiel do original 1.7.10 (Fase 6i) - booster de chama ancorado numa parte do corpo (+mirror).
// NOTA (1.21.1): GL imediato vira PoseStack (pivot/offset/rotacao fieis do
// original) e SHRenderHooks.renderFire do port emite os quads de fogo.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class HeroEffectBooster extends AbstractHeroEffectBooster {
   protected float[] offset = new float[3];
   protected float[] rotation = new float[3];
   protected boolean mirror;
   protected boolean hideFirstPerson;

   public HeroEffectBooster() {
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
      if (!this.hideFirstPerson && (this.anchor == BodyPart.RIGHT_ARM || this.mirror && this.anchor == BodyPart.LEFT_ARM)) {
         this.render(model, player, stack, pass, 0.0625F, true, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, boolean hand,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.conditionals.evaluate(entity)) {
         float mult = this.data.get(entity, 0.0F);
         if (mult > 0.0F) {
            this.pushTexture();
            TextureAtlasSprite[] l = this.bindIcons();
            this.renderBoosters(entity, this.size, mult, scale, (f, f1) -> {
               if (!hand && this.mirror && this.anchor == this.anchor.opposite()) {
                  ModelPart r = this.anchor.getPart(model);
                  model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                     pose.pushPose();
                     this.translateToPart(pose, r);
                     pose.pushPose();
                     pose.translate(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     this.rotate(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                     SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                     pose.popPose();
                     pose.pushPose();
                     pose.translate(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                     this.rotate(pose, this.rotation[0], -this.rotation[1], -this.rotation[2]);
                     SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                     pose.popPose();
                     pose.popPose();
                  });
               } else {
                  if (!hand || this.anchor == BodyPart.RIGHT_ARM) {
                     ModelPart r = this.anchor.getPart(model);
                     model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                        pose.pushPose();
                        this.translateToPart(pose, r);
                        pose.translate(-this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                        this.rotate(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                        SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                        pose.popPose();
                     });
                  }

                  if (this.mirror && this.anchor != this.anchor.opposite() && (!hand || this.anchor == BodyPart.LEFT_ARM)) {
                     ModelPart r = this.anchor.opposite().getPart(model);
                     model.renderParts(entity, r, scale, pose, consumer, packedLight, packedOverlay, color, anim -> {
                        pose.pushPose();
                        this.translateToPart(pose, r);
                        pose.translate(this.offset[0] * scale, this.offset[1] * scale, this.offset[2] * scale);
                        this.rotate(pose, this.rotation[0], this.rotation[1], this.rotation[2]);
                        SHRenderHooks.renderFire(pose, consumer, l[0], l[1], f, f1);
                        pose.popPose();
                     });
                  }
               }
            });
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            this.popTexture();
         }
      }
   }

   // fiel: func_78794_c (translate p/ o pivot da peca) no pipeline atual
   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
   }

   private void rotate(com.mojang.blaze3d.vertex.PoseStack pose, float x, float y, float z) {
      // fiel: glRotatef do original era em graus
      pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(x)));
      pose.mulPose(new Quaternionf().rotateY((float)Math.toRadians(y)));
      pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(z)));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("mirror") && next == JsonToken.BOOLEAN) {
         this.mirror = in.nextBoolean();
      } else if (name.equals("hideFirstPerson") && next == JsonToken.BOOLEAN) {
         this.hideFirstPerson = in.nextBoolean();
      } else if (name.equals("offset") && next == JsonToken.BEGIN_ARRAY) {
         this.offset = JsonHelper.readArray3f(in);
      } else if (name.equals("rotation") && next == JsonToken.BEGIN_ARRAY) {
         this.rotation = JsonHelper.readArray3f(in);
      } else {
         super.read(in, name, next);
      }
   }
}
