package com.fiskmods.heroes.util;
import net.minecraft.world.phys.Vec3;
/** Port fiel de SHRenderHelper (1.7.10): helpers de render/cores (cliente — fase 4). */
public class SHRenderHelper {
   public static final Vec3 WHITE = new Vec3(1.0, 1.0, 1.0);
   public static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);
   public static final Vec3 BLACK = new Vec3(0.0, 0.0, 0.0);

   // fiel: cor a partir de hex (lógica original)
   public static Vec3 getColorFromHex(int hex) {
      float r = (hex >> 16 & 0xFF) / 255.0F;
      float g = (hex >> 8 & 0xFF) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return new Vec3(r, g, b);
   }

   // fiel: inteiro hex da cor (lógica original)
   public static int getHex(Vec3 color) {
      int r = (int)Math.round(color.x * 255.0);
      int g = (int)Math.round(color.y * 255.0);
      int b = (int)Math.round(color.z * 255.0);
      return r << 16 | g << 8 | b;
   }

   public static int getHex(float[] color) {
      int r = Math.round(color[0] * 255.0F);
      int g = Math.round(color[1] * 255.0F);
      int b = Math.round(color[2] * 255.0F);
      return r << 16 | g << 8 | b;
   }

   // fiel: interpola duas cores (lógica original integral)
   public static Vec3 fade(Vec3 from, Vec3 to, float percentage) {
      percentage = Math.max(0.0F, Math.min(percentage, 1.0F)); // fiel: MathHelper.func_76131_a
      if (percentage == 1.0F) {
         return to;
      } else {
         return percentage == 0.0F ? from : from.scale(1.0F - percentage).add(to.scale(percentage));
      }
   }

   public static Vec3 fade(int from, int to, float percentage) {
      if (percentage == 1.0F) {
         return getColorFromHex(to);
      } else {
         return percentage == 0.0F ? getColorFromHex(from) : fade(getColorFromHex(from), getColorFromHex(to), percentage);
      }
   }
   // fiel: cor GL (1.21.1: via RenderSystem.setShaderColor)
   public static void setGlColor(int color, float alpha) {
      com.mojang.blaze3d.systems.RenderSystem.setShaderColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, alpha);
   }

   public static void setGlColor(int color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(Vec3 color, float alpha) {
      com.mojang.blaze3d.systems.RenderSystem.setShaderColor((float)color.x, (float)color.y, (float)color.z, alpha);
   }

   public static void setGlColor(Vec3 color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(float[] color, float alpha) {
      com.mojang.blaze3d.systems.RenderSystem.setShaderColor(color[0], color[1], color[2], alpha);
   }

   public static void setGlColor(float[] color) {
      setGlColor(color, 1.0F);
   }

   // fiel: hex para RGB (logica original integral)
   public static float[] hexToRGB(int hex) {
      float r = ((hex & 0xFF0000) >> 16) / 255.0F;
      float g = ((hex & 0xFF00) >> 8) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   // fiel: mistura duas cores hex (logica original integral)
   public static int blend(int c1, int c2, float ratio) {
      if (ratio > 1.0F) {
         ratio = 1.0F;
      } else if (ratio < 0.0F) {
         ratio = 0.0F;
      }

      int a1 = c1 >> 24 & 0xFF;
      int r1 = (c1 & 0xFF0000) >> 16;
      int g1 = (c1 & 0xFF00) >> 8;
      int b1 = c1 & 0xFF;
      int a2 = c2 >> 24 & 0xFF;
      int r2 = (c2 & 0xFF0000) >> 16;
      int g2 = (c2 & 0xFF00) >> 8;
      int b2 = c2 & 0xFF;
      float ir = 1.0F - ratio;
      int a = (int)(a1 * ir + a2 * ratio);
      int r = (int)(r1 * ir + r2 * ratio);
      int g = (int)(g1 * ir + g2 * ratio);
      int b = (int)(b1 * ir + b2 * ratio);
      return a << 24 | r << 16 | g << 8 | b;
   }

   // fiel: interpolacao float de ticks de render (logica original: FiskMath.lerp com renderTick)
   public static float interpolate(float curr, float prev) {
      return FiskMath.lerp(prev, curr, com.fiskmods.heroes.common.event.ClientRenderHandler.renderTickPartial);
   }


   // fiel: interpolacao de ticks de render (lógica original)
   public static double interpolate(double prev, double current) {
      return current + (prev - current) * com.fiskmods.heroes.FiskHeroes.proxy.getRenderTickPartial();
   }
   // fiel: decompoe hex ARGB em [r, g, b] (usado por TextureHelper.hueShiftTexture)
   public static int[] hexToRGBI(int hex) {
      int r = (hex & 0xFF0000) >> 16;
      int g = (hex & 0xFF00) >> 8;
      int b = hex & 0xFF;
      return new int[]{r, g, b};
   }


   // NOTA (1.21.1): o original mexia no estado GL global (blend/alphaFunc/
   // lighting) por passe de render do heroi; no pipeline Blaze3D isso vira
   // RenderType — passes reais no lote hero-render. getAlpha devolve 1.0
   // (padrao do glColor corrente no 1.7) para o fluxo dos chamadores valer.
   public static void setupRenderHero(boolean light) {
   }

   public static void finishRenderHero(boolean light) {
   }

   public static void setAlpha(float alpha) {
   }

   public static float getAlpha() {
      return 1.0F;
   }
}
