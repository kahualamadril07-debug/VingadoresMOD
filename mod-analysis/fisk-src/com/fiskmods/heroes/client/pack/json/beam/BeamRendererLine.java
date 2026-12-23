package com.fiskmods.heroes.client.pack.json.beam;

import com.fiskmods.heroes.util.SHRenderHelper;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class BeamRendererLine implements IBeamRenderer {
   private static float prevLineWidth;
   private boolean isGlowing = true;
   private Bloom bloom;

   public BeamRendererLine() {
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
      if (this.bloom == null) {
         double w = (width + height) * scale * 400.0F;
         tessellator.func_78371_b(3);
         GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale0));
         tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, opacity0);
         tessellator.func_78377_a(src.field_72450_a, src.field_72448_b, src.field_72449_c);
         GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale1));
         tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, opacity1);
         tessellator.func_78377_a(dst.field_72450_a, dst.field_72448_b, dst.field_72449_c);
         tessellator.func_78381_a();
      } else {
         int layers = Math.max(MathHelper.func_76128_c((6 + MC.field_71474_y.field_74348_k * 10) * this.bloom.getQuality()), 2);
         float alpha = 1.0F / layers * this.bloom.getStrength();
         if (alpha * opacity0 < 1.0F && alpha * opacity1 < 1.0F || this.isGlowing) {
            GL11.glDepthMask(false);
         }

         for (int layer = 1; layer <= layers; layer++) {
            double size = 0.0;
            if (layer < layers) {
               size = Math.pow((double)layer / layers, this.bloom.getDropoff()) * this.bloom.getSpread();
            } else {
               alpha = 1.0F;
               if (opacity1 >= 1.0F && opacity0 >= 1.0F && !this.isGlowing) {
                  GL11.glDepthMask(true);
               }
            }

            double w = (width + height + size * 2.0) * scale * 400.0;
            tessellator.func_78371_b(3);
            GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale0));
            tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, alpha * opacity0);
            tessellator.func_78377_a(src.field_72450_a, src.field_72448_b, src.field_72449_c);
            GL11.glLineWidth((float)((isFirstPerson ? w * 2.0 : w) * scale1));
            tessellator.func_78369_a((float)color.field_72450_a, (float)color.field_72448_b, (float)color.field_72449_c, alpha * opacity1);
            tessellator.func_78377_a(dst.field_72450_a, dst.field_72448_b, dst.field_72449_c);
            tessellator.func_78381_a();
         }
      }
   }

   @Override
   public void preRender(boolean isAlreadyGlowing) {
      if (this.isGlowing) {
         GL11.glShadeModel(7425);
         GL11.glBlendFunc(770, 32772);
         if (!isAlreadyGlowing) {
            GL11.glEnable(3042);
            GL11.glDisable(2896);
            GL11.glAlphaFunc(516, 0.003921569F);
            SHRenderHelper.setLighting(15728880);
         }
      }

      GL11.glDisable(3553);
      prevLineWidth = GL11.glGetFloat(2849);
   }

   @Override
   public void postRender(boolean isAlreadyGlowing) {
      GL11.glLineWidth(prevLineWidth);
      GL11.glEnable(3553);
      GL11.glDepthMask(true);
      if (this.isGlowing) {
         if (!isAlreadyGlowing) {
            SHRenderHelper.resetLighting();
            GL11.glBlendFunc(770, 771);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }

         GL11.glShadeModel(7424);
      }
   }

   @Override
   public void read(JsonReader in, String name, JsonToken next) throws IOException {
      if (name.equals("isGlowing") && next == JsonToken.BOOLEAN) {
         this.isGlowing = in.nextBoolean();
      } else if (name.equals("bloom")) {
         this.bloom = Bloom.read(in);
      } else {
         in.skipValue();
      }
   }
}
