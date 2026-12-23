package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class BeamRendererLaser implements IBeamRenderer {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/entity/beam.png");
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
      float partialTicks
   ) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float t = MathHelper.func_76141_d(time * 0.1F) - time * 0.2F;
      float alpha = 1.0F;
      float bScale = 1.0F;
      int layers = 6 + MC.field_71474_y.field_74348_k * 10;
      GL11.glPushMatrix();
      GL11.glTranslated(src.field_72450_a, src.field_72448_b, src.field_72449_c);
      SHRenderHelper.faceVec(src, dst);
      if (this.spin != 0.0F) {
         GL11.glRotatef(time * this.spin, 0.0F, 0.0F, 1.0F);
      }

      if (this.bloom != null) {
         layers = Math.max(MathHelper.func_76128_c(layers * this.bloom.getQuality()), 2);
         alpha = 1.0F / layers * this.bloom.getStrength();
         if (this.bloom.scaleToSize()) {
            bScale = Math.min(width, height);
         }
      } else {
         layers = 1;
      }

      double dist = src.func_72438_d(dst);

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
         tessellator.func_78382_b();
         if (layer < layers && this.pulse != null) {
            float segments = MathHelper.func_76143_f(length / Math.max(this.pulse.getLength(), 0.5) * 2.0);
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
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
               tessellator.func_78374_a(w0, h0, l0, 1.0, minV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha1);
               tessellator.func_78374_a(w1, h1, l1, 1.0, maxV);
               tessellator.func_78374_a(-w1, h1, l1, 0.0, maxV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
               tessellator.func_78374_a(-w0, h0, l0, 0.0, minV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha1);
               tessellator.func_78374_a(-w1, -h1, l1, 0.0, maxV);
               tessellator.func_78374_a(w1, -h1, l1, 1.0, maxV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
               tessellator.func_78374_a(w0, -h0, l0, 1.0, minV);
               tessellator.func_78374_a(-w0, -h0, l0, 0.0, minV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha1);
               tessellator.func_78374_a(-w1, h1, l1, 1.0, maxV);
               tessellator.func_78374_a(-w1, -h1, l1, 0.0, maxV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
               tessellator.func_78374_a(-w0, -h0, l0, 0.0, minV);
               tessellator.func_78374_a(-w0, h0, l0, 1.0, minV);
               tessellator.func_78374_a(w0, -h0, l0, 0.0, minV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha1);
               tessellator.func_78374_a(w1, -h1, l1, 0.0, maxV);
               tessellator.func_78374_a(w1, h1, l1, 1.0, maxV);
               tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
               tessellator.func_78374_a(w0, h0, l0, 1.0, minV);
               if (seg == 0) {
                  tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha0);
                  tessellator.func_78374_a(w0, -h0, 0.0, 0.0, 0.0);
                  tessellator.func_78374_a(w0, h0, 0.0, 0.0, 0.0);
                  tessellator.func_78374_a(-w0, h0, 0.0, 0.0, 0.0);
                  tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, 0.0);
               } else if (seg == segments - 1.0F) {
                  tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha1);
                  tessellator.func_78374_a(-w1, h1, length, 0.0, 0.0);
                  tessellator.func_78374_a(w1, h1, length, 0.0, 0.0);
                  tessellator.func_78374_a(w1, -h1, length, 0.0, 0.0);
                  tessellator.func_78374_a(-w1, -h1, length, 0.0, 0.0);
               }
            }
         } else {
            if (this.core != null && !this.core.isAdditive()) {
               GL11.glBlendFunc(770, 771);
            }

            double w0 = w * scale0;
            double w1 = w * scale1;
            double h0 = h * scale0;
            double h1 = h * scale1;
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(-w1, h1, length, 0.0, 0.0);
            tessellator.func_78374_a(w1, h1, length, 0.0, 0.0);
            tessellator.func_78374_a(w1, -h1, length, 0.0, 0.0);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, 0.0);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, -h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(w0, h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(-w0, h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, 0.0);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, h0, 0.0, 1.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(w1, h1, length, 1.0, maxV);
            tessellator.func_78374_a(-w1, h1, length, 0.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(-w0, h0, 0.0, 0.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, maxV);
            tessellator.func_78374_a(w1, -h1, length, 1.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, -h0, 0.0, 1.0, minV);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(-w1, h1, length, 1.0, maxV);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78374_a(-w0, h0, 0.0, 1.0, minV);
            tessellator.func_78374_a(w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(w1, -h1, length, 0.0, maxV);
            tessellator.func_78374_a(w1, h1, length, 1.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, h0, 0.0, 1.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(w1, -h1, length, 0.0, 0.0);
            tessellator.func_78374_a(w1, h1, length, 0.0, 0.0);
            tessellator.func_78374_a(-w1, h1, length, 0.0, 0.0);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, 0.0);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(-w0, h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(w0, h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(w0, -h0, 0.0, 0.0, 0.0);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, 0.0);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(-w1, h1, length, 0.0, maxV);
            tessellator.func_78374_a(w1, h1, length, 1.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, h0, 0.0, 1.0, minV);
            tessellator.func_78374_a(-w0, h0, 0.0, 0.0, minV);
            tessellator.func_78374_a(w0, -h0, 0.0, 1.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(w1, -h1, length, 1.0, maxV);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78374_a(-w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(-w1, -h1, length, 0.0, maxV);
            tessellator.func_78374_a(-w1, h1, length, 1.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(-w0, h0, 0.0, 1.0, minV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity1);
            tessellator.func_78374_a(w1, h1, length, 1.0, maxV);
            tessellator.func_78374_a(w1, -h1, length, 0.0, maxV);
            tessellator.func_78369_a((float)c.field_72450_a, (float)c.field_72448_b, (float)c.field_72449_c, alpha * opacity0);
            tessellator.func_78374_a(w0, -h0, 0.0, 0.0, minV);
            tessellator.func_78374_a(w0, h0, 0.0, 1.0, minV);
         }

         tessellator.func_78381_a();
      }

      GL11.glPopMatrix();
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
         SHRenderHelper.setLighting(15728880);
      }

      GL11.glShadeModel(7425);
      GL11.glBlendFunc(770, 32772);
      MC.func_110434_K().func_110577_a(TEXTURE);
   }

   @Override
   public void postRender(boolean isAlreadyLit) {
      if (!isAlreadyLit) {
         SHRenderHelper.resetLighting();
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
