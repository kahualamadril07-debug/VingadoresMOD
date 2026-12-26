// Port fiel do original 1.7.10 (Fase 6i) - chamas de fogo humano (Human Torch) nos bracos/cabeca/corpo.
// NOTA (1.21.1): condicao EntityBookPlayer/animado vira Player +
// !DisplayEntity.isInanimate (sem equivalente direto do func_82150_aj);
// chamas via SHRenderHooks.renderFire do port em PoseStack (pivot fiel).
package com.fiskmods.heroes.client.render.hero.effect;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.ModelBipedMultiLayer;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.player.DisplayEntity;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaternionf;

public class HeroEffectFlames extends HeroEffectJson {
   protected boolean fullSuit = false;
   protected float scaleRatio = 1.0F;
   protected float opacity = 1.0F;

   public HeroEffectFlames() {
   }

   @Override
   public boolean shouldRenderPass(ModelBipedMultiLayer model, Entity entity, int pass) {
      return pass == 1;
   }

   @Override
   public void postRenderBody(
      ModelBipedMultiLayer model, Entity entity, int pass, float f, float f1, float f2, float f3, float f4, float f5,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (entity instanceof LivingEntity) {
         LivingEntity living = (LivingEntity)entity;
         if ((living.isInvisible() || living instanceof Player && !DisplayEntity.isInanimate(living))
            && (!this.fullSuit || HeroTracker.has(living))
            && this.conditionals.evaluate(entity)) {
            float mask = 1.0F - Vars.MASK_OPEN_TIMER2.interpolate(living);
            if (this.opacity < 1.0F) {
               org.lwjgl.opengl.GL11.glDepthMask(false);
               com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.opacity);
            }

            if (this.scaleRatio != 0.0F) {
               this.renderArm(model.rightArm, pose, consumer);
               this.renderArm(model.leftArm, pose, consumer);
            }

            if (mask > 0.0F) {
               pose.pushPose();
               model.head.visible = true;
               this.translateToPart(pose, model.head);
               pose.translate(0.0F, 0.1F, 0.0F);
               com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 0.3F);
               SHRenderHooks.renderFire(pose, consumer, 0.6F, 2.0F * mask);
               pose.translate(0.0F, -0.1F, 0.0F);
               SHRenderHooks.renderFire(pose, consumer, 0.65F, 1.1F * mask);
               pose.popPose();
               pose.pushPose();
               model.body.visible = true;
               this.translateToPart(pose, model.body);
               pose.translate(0.0F, 0.2F, 0.0F);
               pose.scale(1.0F, 1.0F, 0.75F);
               SHRenderHooks.renderFire(pose, consumer, 0.5F, 1.8F * mask);
               pose.popPose();
            }

            if (this.opacity < 1.0F) {
               com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               org.lwjgl.opengl.GL11.glDepthMask(true);
            }
         }
      }
   }

   @Override
   public void postRenderArm(
      ModelBipedMultiLayer model, Player player, ItemStack stack, HeroIteration iter, int pass,
      com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      if (this.scaleRatio != 0.0F && (!this.fullSuit || HeroTracker.has(player)) && this.conditionals.evaluate(player)) {
         if (this.opacity < 1.0F) {
            org.lwjgl.opengl.GL11.glDepthMask(false);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, this.opacity);
         }

         this.renderArm(model.rightArm, pose, consumer);
         if (this.opacity < 1.0F) {
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
            org.lwjgl.opengl.GL11.glDepthMask(true);
         }
      }
   }

   public void renderArm(ModelPart model, com.mojang.blaze3d.vertex.PoseStack pose, com.mojang.blaze3d.vertex.VertexConsumer consumer) {
      pose.pushPose();
      model.visible = true;
      this.translateToPart(pose, model);
      if (model.x > 0.0F) {
         pose.scale(-1.0F, 1.0F, 1.0F);
      }

      pose.translate(-0.0625F, 0.65F, 0.0F);
      SHRenderHooks.renderFire(pose, consumer, 0.325F / this.scaleRatio, 1.9F * this.scaleRatio);
      pose.popPose();
   }

   private void translateToPart(com.mojang.blaze3d.vertex.PoseStack pose, ModelPart r) {
      pose.translate(r.x, r.y, r.z);
      pose.mulPose(new Quaternionf().rotateZ(r.zRot));
      pose.mulPose(new Quaternionf().rotateY(r.yRot));
      pose.mulPose(new Quaternionf().rotateX(r.xRot));
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("requiresFullSuit") && next == JsonToken.BOOLEAN) {
         this.fullSuit = in.nextBoolean();
      } else if (name.equals("scaleRatio") && next == JsonToken.NUMBER) {
         this.scaleRatio = (float)in.nextDouble();
      } else if (name.equals("opacity") && next == JsonToken.NUMBER) {
         this.opacity = (float)in.nextDouble();
      } else {
         in.skipValue();
      }
   }
}
