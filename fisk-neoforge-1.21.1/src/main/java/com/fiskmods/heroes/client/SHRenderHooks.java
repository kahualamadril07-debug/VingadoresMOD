package com.fiskmods.heroes.client;

import com.fiskmods.heroes.client.pack.json.trail.JsonTrail;
import com.fiskmods.heroes.client.pack.json.trail.JsonTrailFlicker;
import com.fiskmods.heroes.client.render.Lightning;
import com.fiskmods.heroes.client.render.LightningData;
import com.fiskmods.heroes.common.config.SHClientConfig;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.speedster.TrailHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de SHRenderHooks (1.7.10) — métodos de raio usados nesta fase;
 * o restante (fire/itens/blocos em GL imediato) entra com os lotes render/item.
 * NOTA (1.21.1): os métodos ganham o PoseStack explícito (o original usava o
 * modelview global); o modo de linhas antigo (glLineWidth) desenha linhas de
 * 1px (sem equivalente de largura no pipeline).
 */
public class SHRenderHooks {
   // fiel: SHHelper.createLightning/branchLightning originais (único chamador é
   // doLightningAura; Lightning é classe de cliente, então moram aqui)
   private static Lightning createLightning(Vec3 color, long seed, float length, float scale) {
      Random rand = new Random();
      if (seed != 0L) {
         rand.setSeed(seed);
      }

      Lightning lightning = new Lightning(rand.nextFloat() * length, scale, color)
         .setRotation(rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F);
      branchLightning(lightning, rand, length, scale, 0);
      return lightning;
   }

   private static void branchLightning(Lightning parent, Random rand, float length, float scale, int branch) {
      Lightning lightning = new Lightning(rand.nextFloat() * length, scale)
         .setRotation(rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F);
      parent.addChild(lightning);
      if (branch < 10 && rand.nextDouble() < 1.0 - branch * 0.1) {
         branchLightning(lightning, rand, length, scale, ++branch);
      }

      if (rand.nextDouble() < 0.1) {
         branchLightning(parent, rand, length, scale, 7);
      }
   }

   public static void doLightningAura(LivingEntity entity, Vec3 color, int density, float spread, float length) {
      float scale = Vars.SCALE.interpolate(entity);

      for (int i = 0; i < density; i++) {
         double d0 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         double d1 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         double d2 = entity.getRandom().nextFloat() * 2.0F - 1.0F;
         if (d0 * d0 + d1 * d1 + d2 * d2 >= 1.0) {
            double d3 = d0 * entity.getBbWidth() / 4.0 * spread;
            double d4 = (d1 * spread * scale + entity.getBbHeight()) / 2.0;
            double d5 = d2 * entity.getBbWidth() / 4.0 * spread;
            Lightning lightning = createLightning(color, 0L, length * scale, scale);
            TrailHandler.getLightningData(entity).add(new LightningData(lightning, d3, d4, d5));
         }
      }
   }

   public static void doLightningAura(LivingEntity entity, JsonTrail trail) {
      if (trail.flicker != null) {
         JsonTrailFlicker f = trail.flicker.get();
         doLightningAura(entity, trail.flicker.getVecColor(entity), f.getDensity(), f.getSpread(), f.getLength());
      }
   }

   public static void renderLightning(PoseStack poseStack, Lightning lightning, float opacity) {
      if (lightning.rotateAngleZ != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateZ(lightning.rotateAngleZ * Mth.DEG_TO_RAD));
      }

      if (lightning.rotateAngleY != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateY(lightning.rotateAngleY * Mth.DEG_TO_RAD));
      }

      if (lightning.rotateAngleX != 0.0F) {
         poseStack.mulPose(new Quaternionf().rotateX(lightning.rotateAngleX * Mth.DEG_TO_RAD));
      }

      drawLightningLine(
         poseStack,
         new Vec3(0.0, 0.0, 0.0),
         new Vec3(0.0, lightning.length, 0.0),
         5.0F,
         1.0F,
         lightning.lightningColor,
         lightning.scale,
         opacity,
         opacity
      );
      poseStack.translate(0.0, lightning.length, 0.0);

      for (Lightning lightning1 : lightning.children) {
         poseStack.pushPose();
         renderLightning(poseStack, lightning1, opacity);
         poseStack.popPose();
      }
   }

   // NOTA (1.21.1): overload sem PoseStack do original — os chamadores do port
   // usam a versão com PoseStack (modelview global não existe mais)
   public static void drawLightningLine(Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd) {
      drawLightningLine(new PoseStack(), start, end, lineWidth, innerLineWidth, color, scale, alphaStart, alphaEnd, false);
   }

   public static void drawLightningLine(PoseStack poseStack, Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd) {
      drawLightningLine(poseStack, start, end, lineWidth, innerLineWidth, color, scale, alphaStart, alphaEnd, false);
   }

   public static void drawLightningLine(
      PoseStack poseStack, Vec3 start, Vec3 end, float lineWidth, float innerLineWidth, Vec3 color, float scale, float alphaStart, float alphaEnd, boolean ignoreOld
   ) {
      if (start != null && end != null) {
         if (SHClientConfig.oldLightning.test() && !ignoreOld) {
            if (lineWidth > 0.0F) {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
               buffer.addVertex(poseStack.last().pose(), (float)start.x, (float)start.y, (float)start.z).setColor((float)color.x, (float)color.y, (float)color.z, alphaStart);
               buffer.addVertex(poseStack.last().pose(), (float)end.x, (float)end.y, (float)end.z).setColor((float)color.x, (float)color.y, (float)color.z, alphaEnd);
               BufferUploader.drawWithShader(buffer.build());
            }

            if (innerLineWidth > 0.0F) {
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
               buffer.addVertex(poseStack.last().pose(), (float)start.x, (float)start.y, (float)start.z).setColor(1.0F, 1.0F, 1.0F, Math.max(alphaStart - 0.2F, 0.0F));
               buffer.addVertex(poseStack.last().pose(), (float)end.x, (float)end.y, (float)end.z).setColor(1.0F, 1.0F, 1.0F, Math.max(alphaEnd - 0.2F, 0.0F));
               BufferUploader.drawWithShader(buffer.build());
            }
         } else {
            float[] afloat = new float[]{(float)color.x, (float)color.y, (float)color.z};
            double length = start.distanceTo(end);
            int ao = Minecraft.getInstance().options.graphicsMode().get().ordinal();
            int layers = 6 + ao * 3;
            poseStack.pushPose();
            poseStack.translate(start.x, start.y, start.z);
            faceVec(poseStack, start, end);

            for (int layer = 0; layer <= layers; layer++) {
               double size = (innerLineWidth * 0.6 + (layer < layers ? lineWidth * layer * layer * (0.125 / layers) : 0.0)) * scale;
               double width = size / 48.0;
               float opacityStart;
               float opacityEnd;
               if (layer < layers) {
                  RenderSystem.depthMask(false);
                  opacityStart = alphaStart * 0.5F / layers;
                  opacityEnd = alphaEnd * 0.5F / layers;
               } else {
                  RenderSystem.depthMask(true);
                  opacityStart = Math.max(alphaStart - 0.2F, 0.0F);
                  opacityEnd = Math.max(alphaEnd - 0.2F, 0.0F);
                  afloat = new float[]{1.0F, 1.0F, 1.0F};
               }

               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, -width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, -width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityEnd, width, -width, length);
               v(buffer, poseStack, afloat, opacityEnd, width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, length);
               v(buffer, poseStack, afloat, opacityStart, -width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, width, -width, 0.0);
               v(buffer, poseStack, afloat, opacityStart, -width, -width, 0.0);
               BufferUploader.drawWithShader(buffer.build());
            }

            poseStack.popPose();
         }
      }
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, float[] color, float alpha, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor(color[0], color[1], color[2], alpha);
   }

   // fiel: SHRenderHelper.faceVec(src, dst) original (yaw/pitch por atan2)
   private static void faceVec(PoseStack poseStack, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      poseStack.mulPose(new Quaternionf().rotateY(-yaw * Mth.DEG_TO_RAD));
      poseStack.mulPose(new Quaternionf().rotateX(pitch * Mth.DEG_TO_RAD));
   }

   // fiel: progresso do swing interpolado (Vars.SWING_PROGRESS) — fase 6b
   public static float getSwingProgress(LivingEntity entity, float partialTicks) {
      float f = Vars.SWING_PROGRESS.get(entity) - Vars.SWING_PROGRESS.getPrev(entity);
      return Vars.SWING_PROGRESS.getPrev(entity) + (f < 0.0F ? ++f : f) * partialTicks;
   }
}
