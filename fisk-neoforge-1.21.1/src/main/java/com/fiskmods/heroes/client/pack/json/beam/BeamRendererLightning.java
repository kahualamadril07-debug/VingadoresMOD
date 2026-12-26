// Port fiel do original 1.7.10 (Fase 6l) - beam lightning (segmentos aleatorios + bloom/core).
// NOTA (1.21.1): matriz GL vira PoseStack (translate/faceVec local/rot90 por
// segmento); Vec3 imutavel (clamps por reconstrucao); o scale(-1) do
// preRender nao tem PoseStack aqui (omitido); setLighting nao existe (F6h).
package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.RandFunc;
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
import java.util.function.BiFunction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

public class BeamRendererLightning implements IBeamRenderer {
   private RandFunc rand = new RandFunc();
   private int amount = 1;
   private double intensity = 1.0;
   private double changeRate = 0.5;
   private float[] bounds;
   private BiFunction<Double, Float, Integer> segments = (dist, scale) -> 3;
   private Bloom bloom;
   private CoreRender core;

   public BeamRendererLightning() {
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
      double dist = src.distanceTo(dst);
      float alpha = 1.0F;
      float bScale = 1.0F;
      int segs = this.segments.apply(dist, scale * 16.0F);
      int layers = 3 + MC.options.graphicsMode().get().ordinal() * 4;
      pose.pushPose();
      pose.translate(-src.x, -src.y, -src.z);
      faceVec(pose, dst, src);
      pose.mulPose(new Quaternionf().rotateX((float)Math.PI / 2.0F));
      if (this.bloom != null) {
         layers = Math.max((int)(layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      this.rand.set(seed, anchor.tickCount, this.changeRate);

      for (int i = 0; i < this.amount; i++) {
         Vec3 segSrc = new Vec3(0.0, 0.0, 0.0);

         for (int seg = 0; seg < segs; seg++) {
            Vec3 segDst;
            if (seg < segs - 1) {
               float f = (float)((Math.PI / 2) * this.intensity * (1.0 - (double)seg / segs) / dist);
               segDst = new Vec3(0.0, (seg + 1) * dist / segs, 0.0);
               segDst = segDst.xRot(this.rand.next() * f);
               segDst = segDst.zRot(this.rand.next() * f);
            } else {
               segDst = new Vec3(0.0, dist, 0.0);
            }

            if (this.bounds != null) {
               float w = (width / beamScale + height / beamScale) / 2.0F * scale;
               segDst = new Vec3(
                  Mth.clamp((float)segDst.x, -this.bounds[0] * w, this.bounds[0] * w),
                  (float)segDst.y,
                  Mth.clamp((float)segDst.z, -this.bounds[1] * w, this.bounds[1] * w)
               );
            }

            segDst = new Vec3(segDst.x, Mth.clamp((float)segDst.y, 0.0F, (float)dist), segDst.z);
            double segLength = segSrc.distanceTo(segDst);
            double d0 = FiskMath.lerp(scale0, scale1, (double)seg / segs);
            double d1 = FiskMath.lerp(scale0, scale1, (seg + 1.0) / segs);
            pose.pushPose();
            pose.translate(segSrc.x, segSrc.y, segSrc.z);
            faceVec(pose, segSrc, segDst);

            for (int layer = 1; layer <= layers; layer++) {
               double length = segLength;
               double size = 0.0;
               float a = alpha;
               Vec3 c = color;
               if (layer >= layers) {
                  GL11.glDepthMask(true);
                  if (this.core == null) {
                     break;
                  }

                  if (!this.core.isAdditive()) {
                     GL11.glBlendFunc(770, 771);
                  }

                  length += size * scale / 2.0;
                  c = SHRenderHelper.getColorFromHex(this.core.getColor());
                  a = 1.0F;
               } else {
                  GL11.glDepthMask(false);
                  size = Math.pow((double)layer / layers, this.bloom.getDropoff()) * this.bloom.getSpread();
               }

               double w = (width + size * bScale) * scale / 2.0;
               double h = (height + size * bScale) * scale / 2.0;
               double w0 = w * d0;
               double w1 = w * d1;
               double h0 = h * d0;
               double h1 = h * d1;
               BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
               vertex(buffer, pose, c, a * opacity0, w0, h0, 0.0);
               vertex(buffer, pose, c, a * opacity1, w, h, length);
               vertex(buffer, pose, c, a * opacity1, -w, h, length);
               vertex(buffer, pose, c, a * opacity0, -w0, h0, 0.0);
               vertex(buffer, pose, c, a * opacity1, -w, -h, length);
               vertex(buffer, pose, c, a * opacity1, w, -h, length);
               vertex(buffer, pose, c, a * opacity0, w0, -h0, 0.0);
               vertex(buffer, pose, c, a * opacity0, -w0, -h0, 0.0);
               vertex(buffer, pose, c, a * opacity1, -w, h, length);
               vertex(buffer, pose, c, a * opacity1, -w, -h, length);
               vertex(buffer, pose, c, a * opacity0, -w0, h0, 0.0);
               vertex(buffer, pose, c, a * opacity0, w0, h0, 0.0);
               vertex(buffer, pose, c, a * opacity0, w0, -h0, 0.0);
               vertex(buffer, pose, c, a * opacity1, w, -h, length);
               vertex(buffer, pose, c, a * opacity1, w, h, length);
               vertex(buffer, pose, c, a * opacity0, w0, h0, 0.0);
               if (layer >= layers || seg == 0) {
                  vertex(buffer, pose, c, a * opacity0, w0, -h0, 0.0);
                  vertex(buffer, pose, c, a * opacity0, w0, h0, 0.0);
                  vertex(buffer, pose, c, a * opacity0, -w0, h0, 0.0);
                  vertex(buffer, pose, c, a * opacity0, -w0, -h0, 0.0);
               }

               if (layer >= layers || seg == segs - 1) {
                  vertex(buffer, pose, c, a * opacity1, -w, h, length);
                  vertex(buffer, pose, c, a * opacity1, w, h, length);
                  vertex(buffer, pose, c, a * opacity1, w, -h, length);
                  vertex(buffer, pose, c, a * opacity1, -w, -h, length);
               }

               if (layer >= layers) {
                  vertex(buffer, pose, c, a * opacity0, -w, h, 0.0);
                  vertex(buffer, pose, c, a * opacity0, w, h, 0.0);
                  vertex(buffer, pose, c, a * opacity0, w, -h, 0.0);
                  vertex(buffer, pose, c, a * opacity0, -w, -h, 0.0);
                  vertex(buffer, pose, c, a * opacity1, w, -h, length);
                  vertex(buffer, pose, c, a * opacity1, w, h, length);
                  vertex(buffer, pose, c, a * opacity1, -w, h, length);
                  vertex(buffer, pose, c, a * opacity1, -w, -h, length);
               }

               BufferUploader.drawWithShader(buffer.build());
               if (layer >= layers && !this.core.isAdditive()) {
                  GL11.glBlendFunc(770, 32772);
               }
            }

            pose.popPose();
            segSrc = segDst;
         }
      }

      pose.popPose();
   }

   private static void vertex(BufferBuilder buffer, PoseStack pose, Vec3 c, float alpha, double x, double y, double z) {
      buffer.addVertex(pose.last().pose(), (float)x, (float)y, (float)z).setColor((float)c.x, (float)c.y, (float)c.z, alpha);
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

   @Override
   public void preRender(boolean isAlreadyLit) {
      // NOTA (1.21.1): glPushMatrix/glScalef(-1,-1,-1) do original omitidos
      // (sem PoseStack nesta assinatura — o flip era da matriz GL global)
      if (!isAlreadyLit) {
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glAlphaFunc(516, 0.003921569F);
         // NOTA (1.21.1): SHRenderHelper.setLighting nao existe no port
      }

      GL11.glShadeModel(7425);
      GL11.glBlendFunc(770, 32772);
      GL11.glDisable(3553);
   }

   @Override
   public void postRender(boolean isAlreadyLit) {
      if (!isAlreadyLit) {
         // NOTA (1.21.1): SHRenderHelper.resetLighting nao existe no port
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }

      GL11.glEnable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7424);
      // NOTA (1.21.1): GL11.glPopMatrix do flip omitido (ver preRender)
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("amount") && next == JsonToken.NUMBER) {
         this.amount = (int)in.nextDouble();
      } else if (name.equals("segments")) {
         if (next == JsonToken.NUMBER) {
            int i = (int)in.nextDouble();
            this.segments = (dist, scale) -> 3;
         } else if (next == JsonToken.BEGIN_OBJECT) {
            int min = 3;
            double spacing = 3.0;
            in.beginObject();

            while (in.hasNext()) {
               if (in.peek() == JsonToken.NAME) {
                  name = in.nextName();
                  if (name.equals("min") && in.peek() == JsonToken.NUMBER) {
                     min = (int)in.nextDouble();
                     continue;
                  }

                  if (name.equals("spacing") && in.peek() == JsonToken.NUMBER) {
                     spacing = in.nextDouble();
                     continue;
                  }
               }

               in.skipValue();
            }

            in.endObject();
            int i = min;
            double d = spacing;
            this.segments = (dist, scale) -> Math.max((int)(dist / d / scale.floatValue()), i);
         } else {
            in.skipValue();
         }
      } else if (name.equals("intensity") && next == JsonToken.NUMBER) {
         this.intensity = in.nextDouble();
      } else if (name.equals("changeRate") && next == JsonToken.NUMBER) {
         this.changeRate = in.nextDouble();
      } else if (name.equals("bounds") && next == JsonToken.BEGIN_ARRAY) {
         this.bounds = JsonHelper.readArray(in, new float[2], f -> f);
      } else if (name.equals("core")) {
         this.core = CoreRender.read(in);
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
