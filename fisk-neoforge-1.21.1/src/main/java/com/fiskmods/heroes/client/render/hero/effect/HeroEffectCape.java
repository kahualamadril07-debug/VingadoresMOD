// Port fiel do original 1.7.10 (Fase 6d) - capa segmentada com fisica (vanilla adaptada).
// NOTA (1.21.1): matrizes GL11/Tessellator viram PoseStack/VertexConsumer
// (sequencia de vertices e calculos literais); o transform do cubo
// (func_78794_c) usa a pose da ModelPart (x/y/z ja em unidades de bloco);
// o gancho postRenderBody/Arm ligado no lote hero-render (pose/consumer).
// SRGs sem equivalente mapeado
// no ramo de fisica (chasingPos removido no 1.21.1; timers 71107/71109)
// valem 0.0F com NOTA inline ate o lote de perspectiva.
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.client.pack.json.FloatData;
import com.fiskmods.heroes.client.pack.json.hero.BodyPart;
import com.fiskmods.heroes.client.pack.json.hero.MultiTexture;
import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHClientUtils;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

public class HeroEffectCape extends HeroEffectJson {
   protected MultiTexture texture = MultiTexture.undefined();
   protected BodyPart anchor = BodyPart.BODY;
   protected FloatData data = FloatData.NULL;
   protected int length = 24;
   protected boolean wide;

   public HeroEffectCape() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return this.texture.hasTexture(pass) || !HeroRenderer.Pass.isTexturePass(pass);
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float scale,
      PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      this.render(model, entity, model.getArmorStack(entity), pass, scale, pose, consumer, packedLight, packedOverlay, color);
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.anchor == BodyPart.RIGHT_ARM) {
         this.render(model, player, stack, pass, 0.0625F, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   protected void render(
      ModelBipedMultiLayer model, Entity entity, ItemStack stack, int pass, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.conditionals.evaluate(entity)) {
         ModelPart r = this.anchor.getPart(model);
         this.renderCape(model, r, entity, stack, pass, this.length, pose, consumer, packedLight, packedOverlay, color);
      }
   }

   public void renderCape(
      ModelBipedMultiLayer model, ModelPart renderer, Entity entity, ItemStack stack, int layer, int capeLength, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      int texWidth = this.wide ? 16 : 14;
      float quality = 1.0F;
      float segments = 200.0F * quality;
      float width = texWidth * 0.0625F;
      float length = capeLength * 0.0625F / segments;
      float f2 = 0.0F;
      float f4 = 1.0F;
      float f5 = 0.0F;
      float f11 = 0.0F;
      float f12 = 0.0F;
      float f13 = capeLength / 32.0F;
      float f14 = texWidth / 64.0F;
      pose.pushPose();
      RenderSystem.enableCull();
      // fiel: func_78794_c(0.0625) — transform da parte ancora (pins em blocos)
      pose.translate(renderer.x, renderer.y, renderer.z);
      pose.mulPose(new Quaternionf().rotateZ(renderer.zRot));
      pose.mulPose(new Quaternionf().rotateY(renderer.yRot));
      pose.mulPose(new Quaternionf().rotateX(renderer.xRot));
      pose.translate(0.0F, -0.02F, 0.1575F);
      this.pushTexture();
      this.bindTexture(entity, model.armorSlot, this.texture, layer);
      if (entity instanceof Player) {
         Player player = (Player)entity;
         if (!DisplayEntity.isInanimate(player)) {
            float scale = Vars.SCALE.interpolate(entity);
            // NOTA: chasingPosX/Y/Z (field_71094_bP etc.) removidos no
            // 1.21.1 — diferencas valem 0 ate o lote de perspectiva
            double d3 = 0.0;
            double d4 = 0.0;
            double d0 = 0.0;
            float bodyYaw = SHRenderHelper.interpolate(player.yHeadRot, player.yHeadRotO);
            double d1 = Mth.sin(bodyYaw * (float)Math.PI / 180.0F);
            double d2 = -Mth.cos(bodyYaw * (float)Math.PI / 180.0F);
            float f7 = (float)d4 * 10.0F;
            if (f7 < -6.0F) {
               f7 = -6.0F;
            }

            if (f7 > 32.0F) {
               f7 = 32.0F;
            }

            float f8 = (float)(d3 * d1 + d0 * d2) * 100.0F;
            float f9 = (float)(d3 * d2 - d0 * d1) * 100.0F;
            if (f8 < 0.0F) {
               f8 = 0.0F;
            }

            // NOTA: field_71109_bG/field_71107_bF sem mapeamento confirmado
            float f10 = FiskMath.lerp(0.0F, 0.0F, f7);
            f7 += Mth.sin(FiskMath.lerp(player.fallDistance, player.fallDistance, f7) / scale * 6.0F) * 32.0F * f10;
            f11 = Mth.clamp(f8 / 2.0F + f7, 0.0F, 110.0F);
            f12 = f11 / 100.0F;
            float f = this.data.get(player, 0.0F);
            float f1 = 1.0F - f * f * 0.8F;
            f2 = -0.261799F;
            float f3 = 1.0F;
            f4 = 1.0F - Math.min(f * 2.0F, 1.0F);
            f5 = Mth.clamp((f - 0.5F) * 2.0F, 0.0F, 1.0F);
            Vec3 motion = Vectors.multiply(SHClientUtils.getMotion(player), 1.0F / scale);
            if (motion.y < 0.0) {
               motion = motion.normalize();
               f3 = 1.0F - (float)Math.pow(-motion.y, 1.5);
            }

            f2 = f3 * -1.570796F + (1.0F - f3) * f2;
            pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians((6.0F + f11) * f4 + 6.0F * f5)));
         }
      }

      if (f2 == 0.0F) {
         pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(6.0F)));
      }

      for (int i = 0; i < 2; i++) {
         pose.pushPose();
         if (f4 > 0.0F) {
            for (int j = 0; j < segments; j++) {
               pose.mulPose(new Quaternionf().rotateX((float)Math.toRadians(Mth.cos(f12 * 1.5F) * f12 / quality * f4)));
               if (i == 0) {
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F, 0.0, 0.0, 0.0, f13 / segments * j);
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F, length, 0.0, 0.0, f13 / segments * (j + 1));
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               } else {
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F, length, 0.0, f14, f13 / segments * (j + 1));
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F, length, 0.0, f14 * 2.0F, f13 / segments * (j + 1));
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F, 0.0, 0.0, f14 * 2.0F, f13 / segments * j);
                  this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F, 0.0, 0.0, f14, f13 / segments * j);
               }

               pose.translate(0.0F, length, 0.0F);
            }
         } else {
            float fn = 1.0F + f5 * (float)(f2 / Math.PI * 2.0);
            float fm = 1.0F - fn;
            if (i == 0) {
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, 0.0, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, 0.0, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, 0.0, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, 0.0, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, 0.0, 0.0, f14 / 2.0F, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            } else {
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.75F * fm, -0.4F * fm, 0.0, f14, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, width / 2.0F * fn + width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.75F * fm, -0.4F * fm, 0.0, f14 + f14, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, 0.0, 0.0, f14 + f14 / 2.0F, 0.0);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 2.25F * fm, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * 0.3F * 0.0625F, 0.0, f14 + f14, f13 * 0.3F);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.9F * fm, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.1F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.4F * fm) * 0.0625F, 0.0, f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn, capeLength * (1.0F + 0.4F * fm) * 0.0625F, 0.0, f14 + f14, f13);
               this.vertex(pose, consumer, packedLight, packedOverlay, color, -width / 2.0F * fn - width * 0.25F * fm, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14, f13 * (1.0F - 0.4F * fm));
               this.vertex(pose, consumer, packedLight, packedOverlay, color, 0.0, capeLength * (1.0F - 0.1F * fm) * 0.0625F, 0.0, f14 + f14 / 2.0F, f13 * (1.0F - 0.1F * fm));
            }
         }

         pose.popPose();
      }

      this.popTexture();
      RenderSystem.disableCull();
      pose.popPose();
   }

   // NOTA: o 1.7 nao emitia normal (fixed-function) — (0,0,1) ate o lote de passes
   private void vertex(PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, double x, double y, double z, double u, double v) {
      consumer.addVertex(pose.last().pose(), (float)x, (float)y, (float)z)
         .setColor(color)
         .setUv((float)u, (float)v)
         .setNormal(0.0F, 0.0F, 1.0F)
         .setLight(packedLight)
         .setOverlay(packedOverlay);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("texture")) {
         this.texture = MultiTexture.read(in);
      } else if (name.equals("length") && next == JsonToken.NUMBER) {
         this.length = (int)in.nextDouble();
      } else if (name.equals("wide") && next == JsonToken.BOOLEAN) {
         this.wide = in.nextBoolean();
      } else if (name.equals("anchor") && next == JsonToken.STRING) {
         this.anchor = BodyPart.getOrDefault(in.nextString(), BodyPart.BODY);
      } else if (name.equals("data")) {
         this.data = FloatData.read(in);
      } else {
         in.skipValue();
      }
   }
}
