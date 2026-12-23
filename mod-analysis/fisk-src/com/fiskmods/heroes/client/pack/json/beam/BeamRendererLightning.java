package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.RandFunc;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.BiFunction;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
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
      float partialTicks
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;
      double dist = src.func_72438_d(dst);
      float alpha = 1.0F;
      float bScale = 1.0F;
      int segs = this.segments.apply(dist, scale * 16.0F);
      int layers = 3 + MC.field_71474_y.field_74348_k * 4;
      GL11.glPushMatrix();
      GL11.glTranslated(-src.field_72450_a, -src.field_72448_b, -src.field_72449_c);
      SHRenderHelper.faceVec(dst, src);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      if (this.bloom != null) {
         layers = Math.max(MathHelper.func_76128_c(layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      this.rand.set(seed, anchor.field_70173_aa, this.changeRate);

      for (int i = 0; i < this.amount; i++) {
         Vec3 segSrc = Vec3.func_72443_a(0.0, 0.0, 0.0);

         for (int seg = 0; seg < segs; seg++) {
            Vec3 segDst;
            if (seg < segs - 1) {
               float f = (float)((Math.PI / 2) * this.intensity * (1.0 - (double)seg / segs) / dist);
               segDst = Vec3.func_72443_a(0.0, (seg + 1) * dist / segs, 0.0);
               segDst.func_72440_a(this.rand.next() * f);
               segDst.func_72446_c(this.rand.next() * f);
            } else {
               segDst = Vec3.func_72443_a(0.0, dist, 0.0);
            }

            if (this.bounds != null) {
               float w = (width / beamScale + height / beamScale) / 2.0F * scale;
               segDst.field_72450_a = MathHelper.func_151237_a(segDst.field_72450_a, -this.bounds[0] * w, this.bounds[0] * w);
               segDst.field_72449_c = MathHelper.func_151237_a(segDst.field_72449_c, -this.bounds[1] * w, this.bounds[1] * w);
            }

            segDst.field_72448_b = MathHelper.func_151237_a(segDst.field_72448_b, 0.0, dist);
            double segLength = segSrc.func_72438_d(segDst);
            double d0 = FiskMath.lerp(scale0, scale1, (double)seg / segs);
            double d1 = FiskMath.lerp(scale0, scale1, (seg + 1.0) / segs);
            GL11.glPushMatrix();
            GL11.glTranslated(segSrc.field_72450_a, segSrc.field_72448_b, segSrc.field_72449_c);
            SHRenderHelper.faceVec(segSrc, segDst);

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
               tessellator.func_78382_b();
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
               tessellator.func_78377_a(w0, h0, 0.0);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
               tessellator.func_78377_a(w, h, length);
               tessellator.func_78377_a(-w, h, length);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
               tessellator.func_78377_a(-w0, h0, 0.0);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
               tessellator.func_78377_a(-w, -h, length);
               tessellator.func_78377_a(w, -h, length);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
               tessellator.func_78377_a(w0, -h0, 0.0);
               tessellator.func_78377_a(-w0, -h0, 0.0);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
               tessellator.func_78377_a(-w, h, length);
               tessellator.func_78377_a(-w, -h, length);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
               tessellator.func_78377_a(-w0, -h0, 0.0);
               tessellator.func_78377_a(-w0, h0, 0.0);
               tessellator.func_78377_a(w0, -h0, 0.0);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
               tessellator.func_78377_a(w, -h, length);
               tessellator.func_78377_a(w, h, length);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
               tessellator.func_78377_a(w0, h0, 0.0);
               if (layer >= layers || seg == 0) {
                  tessellator.func_78377_a(w0, -h0, 0.0);
                  tessellator.func_78377_a(w0, h0, 0.0);
                  tessellator.func_78377_a(-w0, h0, 0.0);
                  tessellator.func_78377_a(-w0, -h0, 0.0);
               }

               if (layer >= layers || seg == segs - 1) {
                  tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
                  tessellator.func_78377_a(-w, h, length);
                  tessellator.func_78377_a(w, h, length);
                  tessellator.func_78377_a(w, -h, length);
                  tessellator.func_78377_a(-w, -h, length);
               }

               if (layer >= layers) {
                  tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity0);
                  tessellator.func_78377_a(-w, h, 0.0);
                  tessellator.func_78377_a(w, h, 0.0);
                  tessellator.func_78377_a(w, -h, 0.0);
                  tessellator.func_78377_a(-w, -h, 0.0);
                  tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, a * opacity1);
                  tessellator.func_78377_a(w, -h, length);
                  tessellator.func_78377_a(w, h, length);
                  tessellator.func_78377_a(-w, h, length);
                  tessellator.func_78377_a(-w, -h, length);
               }

               tessellator.func_78381_a();
               if (layer >= layers && !this.core.isAdditive()) {
                  GL11.glBlendFunc(770, 32772);
               }
            }

            GL11.glPopMatrix();
            segSrc = segDst;
         }
      }

      GL11.glPopMatrix();
   }

   @Override
   public void preRender(boolean isAlreadyLit) {
      GL11.glPushMatrix();
      GL11.glScalef(-1.0F, -1.0F, -1.0F);
      if (!isAlreadyLit) {
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glAlphaFunc(516, 0.003921569F);
         SHRenderHelper.setLighting(15728880);
      }

      GL11.glShadeModel(7425);
      GL11.glBlendFunc(770, 32772);
      GL11.glDisable(3553);
   }

   @Override
   public void postRender(boolean isAlreadyLit) {
      if (!isAlreadyLit) {
         SHRenderHelper.resetLighting();
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
      }

      GL11.glEnable(3553);
      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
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
            this.segments = (dist, scale) -> Math.max(MathHelper.func_76128_c(dist / d / scale.floatValue()), i);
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
