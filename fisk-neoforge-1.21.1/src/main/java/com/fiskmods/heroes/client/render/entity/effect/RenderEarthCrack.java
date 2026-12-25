package com.fiskmods.heroes.client.render.entity.effect;

import com.fiskmods.heroes.common.entity.effect.EntityEarthCrack;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.util.Vectors;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderEarthCrack (1.7.10): rachadura de raios entre conjurador e alvo.
 * NOTA (1.21.1): o hex HeroRenderProp/RenderPropSpellcasting entra com o lote
 * render/hero (default fiel 11757311); setupRenderLightning/finishRenderLightning
 * viram estado do RenderSystem; o espaço de desenho (mundo via translate/scale -1
 * do original) é convertido para o espaço do PoseStack do renderer (origem na
 * entidade) subtraindo a posição interpolada da entidade.
 */
public class RenderEarthCrack extends EntityRenderer<EntityEarthCrack> {
   public RenderEarthCrack(EntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(EntityEarthCrack entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      this.doRender(entity, partialTicks, poseStack);
   }

   public void doRender(EntityEarthCrack entity, float partialTicks, PoseStack poseStack) {
      LivingEntity target = entity.target;
      if (target != null) {
         // NOTA: HeroRenderProp.getHex(RenderPropSpellcasting.colorEarthCrack) — lote render/hero
         int hex = 11757311;
         Random rand = new Random();
         Random randPrev = new Random();
         double entityX = Mth.lerp(partialTicks, entity.xo, entity.getX());
         double entityY = Mth.lerp(partialTicks, entity.yo, entity.getY());
         double entityZ = Mth.lerp(partialTicks, entity.zo, entity.getZ());
         double targetX = Mth.lerp(partialTicks, target.xo, target.getX());
         double targetY = Mth.lerp(partialTicks, target.yo, target.getY());
         double targetZ = Mth.lerp(partialTicks, target.zo, target.getZ());
         long seed = -2743867098925L + 1047228L * entity.getId();
         int ao = Minecraft.getInstance().options.graphicsMode().get().ordinal();
         int layers = 3 + ao * 4;
         int segments = 6;
         Vec3 src = Vectors.centerOf(entity);
         Vec3 dst = new Vec3(targetX, targetY, targetZ);
         double d = src.distanceTo(dst);
         float intensity = (float)(1.5 / d) * FiskMath.curveCrests(Math.min((entity.tickCount + partialTicks) / 60.0F * 2.5F, 1.0F));
         float alpha = FiskMath.animate(entity.tickCount + partialTicks, 60.0F, 0.0F, 10.0F, 3.0F) / 2.0F;
         float[] color = SHRenderHelper.hexToRGB(hex);

         // fiel: setupRenderLightning (estado GL) — ver nota da classe
         RenderSystem.enableBlend();
         RenderSystem.blendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL_ONE);
         RenderSystem.depthMask(false);
         RenderSystem.disableCull();

         poseStack.pushPose();
         poseStack.scale(-1.0F, -1.0F, -1.0F);

         for (int i = 0; i < 3; i++) {
            dst = dst.add(0.0, target.getBbHeight() / 4.0F, 0.0);
            segments = 1 + Math.min(Mth.floor(d / 3.0), 8);
            this.renderLightning(poseStack, rand, randPrev, entity.tickCount + i * 1000, layers, src, dst, segments, intensity, color, alpha, seed, entityX, entityY, entityZ);
         }

         d = src.distanceTo(dst) + target.getBbHeight();
         poseStack.pushPose();
         poseStack.translate(-(src.x - entityX), -(src.y - entityY), -(src.z - entityZ));
         faceVec(poseStack, dst, src);

         for (int layer = 0; layer < layers; layer++) {
            double size = (target.getBbWidth() * 2.0F + (layer < layers ? layer * (16.0 / layers) : 0.0)) / 16.0;
            float opacity = alpha / layers;
            float f = 0.0F;
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            // vértices fiéis do cone (o 21o vértice do original era descartado pelo GL_QUADS)
            v(buffer, poseStack, color, f, size, size, d);
            v(buffer, poseStack, color, opacity, size, size, 0.0);
            v(buffer, poseStack, color, opacity, -size, size, 0.0);
            v(buffer, poseStack, color, f, -size, size, d);
            v(buffer, poseStack, color, opacity, -size, -size, 0.0);
            v(buffer, poseStack, color, opacity, size, -size, 0.0);
            v(buffer, poseStack, color, f, size, -size, d);
            v(buffer, poseStack, color, f, -size, -size, d);
            v(buffer, poseStack, color, opacity, -size, size, 0.0);
            v(buffer, poseStack, color, opacity, -size, -size, 0.0);
            v(buffer, poseStack, color, f, -size, -size, d);
            v(buffer, poseStack, color, f, -size, size, d);
            v(buffer, poseStack, color, opacity, size, -size, 0.0);
            v(buffer, poseStack, color, opacity, size, size, 0.0);
            v(buffer, poseStack, color, f, size, size, d);
            v(buffer, poseStack, color, f, size, -size, d);
            v(buffer, poseStack, color, f, size, size, d);
            v(buffer, poseStack, color, opacity, -size, size, 0.0);
            v(buffer, poseStack, color, opacity, size, size, 0.0);
            v(buffer, poseStack, color, f, -size, -size, d);
            BufferUploader.drawWithShader(buffer.build());
         }

         poseStack.popPose();
         poseStack.popPose();

         // fiel: finishRenderLightning (estado GL foi restaurado implicitamente pelo pipeline;
         // depthMask/blend voltam ao padrão do mundo)
         RenderSystem.depthMask(true);
         RenderSystem.defaultBlendFunc();
         RenderSystem.enableCull();
      }
   }

   private void renderLightning(
      PoseStack poseStack, Random rand, Random randPrev, int ticks, int layers, Vec3 src, Vec3 dst, int segments, float intensity, float[] color, float alpha, long seed,
      double entityX, double entityY, double entityZ
   ) {
      for (int layer = 0; layer <= layers; layer++) {
         double size = (0.25 + (layer < layers ? layer * (4.0 / layers) : 0.0)) / 16.0;
         float[] afloat;
         float opacity;
         if (layer < layers) {
            RenderSystem.depthMask(false);
            afloat = color;
            opacity = alpha * 0.5F / layers;
         } else {
            RenderSystem.depthMask(true);
            afloat = new float[]{1.0F, 1.0F, 1.0F};
            opacity = alpha;
         }

         rand.setSeed(seed + ticks / 2 * 10);
         randPrev.setSeed(seed + (ticks - 1) / 2 * 10);
         Vec3 src1 = src;
         Vec3 dst1 = dst;
         poseStack.pushPose();
         poseStack.translate(-(src1.x - entityX), -(src1.y - entityY), -(src1.z - entityZ));
         faceVec(poseStack, dst1, src1);
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.PI / 2.0F));
         double length = src1.distanceTo(dst1);
         src1 = new Vec3(0.0, 0.0, 0.0);

         for (int i = 0; i < segments; i++) {
            float f = (float)i / segments;
            dst1 = new Vec3(0.0, (i + 1) * length / segments, 0.0);
            if (i < segments - 1) {
               float angle = (float)Math.toRadians(90.0F * intensity) * (1.0F - f);
               dst1 = rotateAroundX(dst1, (SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1 = rotateAroundY(dst1, (SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
               dst1 = rotateAroundZ(dst1, (SHRenderHelper.interpolate(rand.nextFloat(), randPrev.nextFloat()) - 0.5F) * 2.0F * angle);
            } else {
               dst1 = new Vec3(0.0, length, 0.0);
            }

            dst1 = new Vec3(dst1.x, Mth.clamp(dst1.y, 0.0, length), dst1.z);
            double segmentLength = src1.distanceTo(dst1);
            poseStack.pushPose();
            poseStack.translate(src1.x, src1.y, src1.z);
            faceVec(poseStack, src1, dst1);
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
            v(buffer, poseStack, afloat, opacity, size, size, segmentLength);
            v(buffer, poseStack, afloat, opacity, size, size, 0.0);
            v(buffer, poseStack, afloat, opacity, -size, size, 0.0);
            v(buffer, poseStack, afloat, opacity, -size, size, segmentLength);
            v(buffer, poseStack, afloat, opacity, -size, -size, 0.0);
            v(buffer, poseStack, afloat, opacity, size, -size, 0.0);
            v(buffer, poseStack, afloat, opacity, size, -size, segmentLength);
            v(buffer, poseStack, afloat, opacity, -size, -size, segmentLength);
            v(buffer, poseStack, afloat, opacity, -size, size, 0.0);
            v(buffer, poseStack, afloat, opacity, -size, -size, 0.0);
            v(buffer, poseStack, afloat, opacity, -size, -size, segmentLength);
            v(buffer, poseStack, afloat, opacity, -size, size, segmentLength);
            v(buffer, poseStack, afloat, opacity, size, -size, segmentLength);
            v(buffer, poseStack, afloat, opacity, size, -size, 0.0);
            v(buffer, poseStack, afloat, opacity, size, size, 0.0);
            v(buffer, poseStack, afloat, opacity, size, size, segmentLength);

            BufferUploader.drawWithShader(buffer.build());
            poseStack.popPose();
            src1 = dst1;
         }

         poseStack.popPose();
      }
   }

   private static void v(BufferBuilder buffer, PoseStack poseStack, float[] color, float alpha, double x, double y, double z) {
      buffer.addVertex(poseStack.last().pose(), (float)x, (float)y, (float)z).setColor(color[0], color[1], color[2], alpha);
   }

   // fiel: SHRenderHelper.faceVec(dst, src) original (yaw/pitch por atan2)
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

   // fiéis: rotações do Vec3 1.7.10 (fórmulas literais)
   private static Vec3 rotateAroundX(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.y * d1 + v.z * d2;
      double d4 = v.z * d1 - v.y * d2;
      return new Vec3(v.x, d4, d3);
   }

   private static Vec3 rotateAroundY(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.z * d2;
      double d4 = v.z * d1 - v.x * d2;
      return new Vec3(d4, v.y, d3);
   }

   private static Vec3 rotateAroundZ(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.y * d2;
      double d4 = v.y * d1 - v.x * d2;
      return new Vec3(d4, d3, v.z);
   }

   @Override
   public ResourceLocation getTextureLocation(EntityEarthCrack entity) {
      return null;
   }
}
