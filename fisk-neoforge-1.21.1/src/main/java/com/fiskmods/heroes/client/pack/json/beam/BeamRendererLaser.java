// Port fiel do original 1.7.10 (Fase 6l) - beam laser texturizado (bloom/pulse/core).
// NOTA (1.21.1): pushes/matriz GL viram PoseStack (translate p/ src + faceVec
// local — padrao SHRenderHooks + spin); quads via BufferBuilder
// POSITION_COLOR_TEX; textura via RenderSystem.setShaderTexture no preRender;
// setLighting/resetLighting nao existem no port (F6h).
package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class BeamRendererLaser implements IBeamRenderer {
   private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/entity/beam.png");
   private float spin;
   private Pulse pulse;
   private Bloom bloom;
   private CoreRender core;

   public BeamRendererLaser() {
   }

   @Override
   public void render(
      Entity anchor,
      float width,
      float height,
      float beamScale,
      Long seed,
      Vec3 src,
      Vec3 dst,
      Vec3 color,
      float opacity0,
      float opacity1,
      float scale0,
      float scale1,
      float time,
      float scale,
      boolean isClientPlayer,
      boolean isFirstPerson,
      float partialTicks,
      PoseStack pose
   ) {
      float t = Mth.frac(time * 0.1F) - time * 0.2F;
      float alpha = 1.0F;
      float bScale = 1.0F;
      int layers = 6 + MC.options.graphicsMode().get().ordinal() * 10;
      pose.pushPose();
      pose.translate(src.x, src.y, src.z);
      faceVec(pose, src, dst);
      if (this.spin != 0.0F) {
         pose.mulPose(new Quaternionf().rotateZ((float)Math.toRadians(time * this.spin)));
      }

      if (this.bloom != null) {
         layers = Math.max((int)(layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      double dist = src.distanceTo(dst);

      for (int layer = 1; layer <= layers; layer++) {
         double size = 0.0;
         Vec3 c = color;
         if (layer >= layers) {
            GL11.glDepthMask(true);
            if (this.core == null) {
               break;
            }

            c = SHRenderHelper.getColorFromHex(this.core.getColor());
            alpha = 1.0F;
         } else {
            GL11.glDepthMask(false);
            size = Math.pow((double)layer / layers, this.bloom.getDropoff()) * this.bloom.getSpread();
         }

         double length = dist;
         double w = (width + size * bScale) * scale / 2.0;
         double h = (height + size * bScale) * scale / 2.0;
         float minV = t * 2.0F;
         float maxV = (float)(length / Math.min(w, h) / 2.0) + minV;
         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         if (layer < layers && this.pulse != null) {
            float segments = Mth.floor(length / Math.max(this.pulse.getLength(), 0.5) * 2.0);
            Function<Integer, Double> func = seg -> this.get(seg, segments, scale, length, time) * FiskMath.lerp(scale0, scale1, seg.intValue() / segments);

            for (int seg = 0; seg < segments; seg++) {
               double l0 = length * seg / segments;
               double l1 = length * (seg + 1) / segments;
               double d0 = func.apply(seg);
               double d1 = func.apply(seg + 1);
               double w0 = w * d0;
               double w1 = w * d1;
               double h0 = h * d0;
               double h1 = h * d1;
               float alpha0 = alpha * FiskMath.lerp(opacity0, opacity1, seg / segments);
               float alpha1 = alpha * FiskMath.lerp(opacity0, opacity1, (seg + 1.0F) / segments);
               vertex(buffer, pose, c, alpha0, w0, h0, l0, 1.0, minV);
               vertex(buffer, pose, c, alpha1, w1, h1, l1, 1.0, maxV);
               vertex(buffer, pose, c, alpha1, -w1, h1, l1, 0.0, maxV);
               vertex(buffer, pose, c, alpha0, -w0, h0, l0, 0.0, minV);
               vertex(buffer, pose, c, alpha0, -w0, -h0, l0, 0.0, minV);
               vertex(buffer, pose, c, alpha1, -w1, -h1, l1, 0.0, maxV);
               vertex(buffer, pose, c, alpha1, w1, -h1, l1, 1.0, maxV);
               vertex(buffer, pose, c, alpha0, w0, -h0, l0, 1.0, minV);
               vertex(buffer, pose, c, alpha0, -w0, -h0, l0, 0.0, minV);
               vertex(buffer, pose, c, alpha1, -w1, h1, l1, 0.0, maxV);
               vertex(buffer, pose, c, alpha1, w1, h1, l1, 1.0, maxV);
               vertex(buffer, pose, c, alpha0, w0, h0, l0, 1.0, minV);
               vertex(buffer, pose, c, alpha0, w0, h0, l0, 0.0, minV);
               vertex(buffer, pose, c, alpha1, w1, h1, l1, 0.0, maxV);
               vertex(buffer, pose, c, alpha1, w1, -h1, l1, 1.0, maxV);
               vertex(buffer, pose, c, alpha0, w0, -h0, l0, 1.0, minV);
               if (seg == 0) {
                  vertex(buffer, pose, c, alpha0, w0, -h0, 0.0, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha0, w0, h0, 0.0, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha0, -w0, h0, 0.0, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha0, -w0, -h0, 0.0, 0.0, 0.0);
               } else if (seg == segments - 1.0F) {
                  vertex(buffer, pose, c, alpha1, -w1, h1, length, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha1, w1, h1, length, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha1, w1, -h1, length, 0.0, 0.0);
                  vertex(buffer, pose, c, alpha1, -w1, -h1, length, 0.0, 0.0);
               }
            }

            BufferUploader.drawWithShader(buffer.build());
         } else {
            if (this.core != null && !this.core.isAdditive()) {
               GL11.glBlendFunc(770, 771);
            }

            double w0 = w * scale0;
            double w1 = w * scale1;
            double h0 = h * scale0;
            double h1 = h * scale1;
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, -w1, -h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, w0, -h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, -h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, -h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, w0, -h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, -h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, 0.0);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, -h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, -h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 1.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 1.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity0, -w0, -h0, 0.0, 0.0, minV);
            vertex(buffer, pose, c, alpha * opacity1, -w1, -h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity1, w1, h1, length, 0.0, maxV);
            vertex(buffer, pose, c, alpha * opacity0, w0, h0, 0.0, 0.0, minV);
         }

         BufferUploader.drawWithShader(buffer.build());
      }

      pose.popPose();
   }

   private static void vertex(BufferBuilder buffer, PoseStack pose, Vec3 c, float alpha, double x, double y, double z, double u, double v) {
      buffer.addVertex(pose.last().pose(), (float)x, (float)y, (float)z)
         .setColor((float)c.x, (float)c.y, (float)c.z, alpha)
         .setUv((float)u, (float)v);
   }

   // fiel: SHRenderHelper.faceVec(src, dst) original (yaw/pitch por atan2) — padrao SHRenderHooks
   private static void faceVec(PoseStack pose, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      pose.mulPose(new Quaternionf().rotateY(-yaw * Mth.DEG_TO_RAD));
      pose.mulPose(new Quaternionf().rotateX(pitch * Mth.DEG_TO_RAD));
   }

   private double get(int seg, double segments, float scale, double length, float time) {
      return 1.0
         + Math.max(Math.sin((time * this.pulse.getFrequency() - seg / segments * length / scale / 16.0) / this.pulse.getLength()) * this.pulse.getSize(), 0.0);
   }

   @Override
   public void preRender(boolean isAlreadyLit) {
      if (!isAlreadyLit) {
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glAlphaFunc(516, 0.003921569F);
         // NOTA (1.21.1): SHRenderHelper.setLighting nao existe no port
      }

      GL11.glShadeModel(7425);
      GL11.glBlendFunc(770, 32772);
      com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, TEXTURE);
   }

   @Override
   public void postRender(boolean isAlreadyLit) {
      if (!isAlreadyLit) {
         // NOTA (1.21.1): SHRenderHelper.resetLighting nao existe no port
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }

      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7424);
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("spin") && next == JsonToken.NUMBER) {
         this.spin = (float)in.nextDouble();
      } else if (name.equals("pulse")) {
         this.pulse = Pulse.read(in);
      } else if (name.equals("core")) {
         this.core = CoreRender.read(in);
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
