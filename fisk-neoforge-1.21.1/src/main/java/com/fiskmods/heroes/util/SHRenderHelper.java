package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector4f;

// fiel: SHRenderHelper original (1.7.10) integral — constantes de cor/FULLBRIGHT, conversoes hex/RGB, fade/blend/shadow/chat-color, alpha via cor corrente, scissor GUI, interpolacao de ticks, faceVec/applyRotation/applyScale (PoseStack), encurtar texto
// NOTA (1.21.1): o estado GL imediato (glColor/glAlphaFunc/lightmap/blend por passe) vira RenderSystem onde ha equivalente de cor/scissor (setGlColor/setAlpha/getAlpha/startGlScissor); setLighting/storeLighting/resetLighting e os pares setup/finish (Lightning/ItemIntoGUI/Hero) ficam no-op documentados — fullbright/passes hoje sao por vertice/RenderType nos chamadores (lote hero-render). faceVec/applyRotation/applyScale ganham overloads PoseStack (o original girava a matriz GL); applyColorFromItemStack le do registro moderno de ItemColors. O campo estatico mc do original nao existe aqui (classe carregada tambem no servidor — Minecraft so e tocado dentro dos metodos de cliente).
public class SHRenderHelper {
   public static final int FULLBRIGHT = 15728880;
   public static final Vec3 WHITE = new Vec3(1.0, 1.0, 1.0);
   public static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);
   public static final Vec3 BLACK = new Vec3(0.0, 0.0, 0.0);

   public SHRenderHelper() {
   }

   // fiel (shape): setLighting/storeLighting/resetLighting originais (lightmap imediato via OpenGlHelper) — sem equivalente no pipeline por vertice do 1.21.1; fullbright hoje e LightTexture.FULL_BRIGHT nos vertices dos chamadores
   public static void setLighting(int lighting) {
   }

   public static void storeLighting() {
   }

   public static void resetLighting() {
   }

   // fiel: setGlColor original (glColor4f) — 1.21.1: RenderSystem.setShaderColor
   public static void setGlColor(int color, float alpha) {
      RenderSystem.setShaderColor((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, alpha);
   }

   public static void setGlColor(int color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(Vec3 color, float alpha) {
      RenderSystem.setShaderColor((float)color.x, (float)color.y, (float)color.z, alpha);
   }

   public static void setGlColor(Vec3 color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(float[] color, float alpha) {
      RenderSystem.setShaderColor(color[0], color[1], color[2], alpha);
   }

   public static void setGlColor(float[] color) {
      setGlColor(color, 1.0F);
   }

   // fiel: applyColorFromItemStack original — 1.21.1: tint do registro de ItemColors no passe dado
   public static void applyColorFromItemStack(ItemStack stack, int pass) {
      setGlColor(Minecraft.getInstance().getItemColors().getColor(stack, pass));
   }

   // fiel: sombras por mascara de bits (logica original integral)
   public static int getShadowColor(int hex) {
      return (hex & 16579836) >> 2 | hex & 0xFF000000;
   }

   public static int getHalfShadowColor(int hex) {
      return (hex & 16711422) >> 1 | hex & 0xFF000000;
   }

   // fiel: getChatColor original — decomposicao ordinal da cor de chat (primeiras 16 cores identicas no 1.21.1)
   public static int getChatColor(EnumChatFormatting color, boolean shadow) {
      int i = color.ordinal() + (shadow ? 16 : 0);
      int j = (i >> 3 & 1) * 85;
      int r = (i >> 2 & 1) * 170 + j;
      int g = (i >> 1 & 1) * 170 + j;
      int b = (i >> 0 & 1) * 170 + j;
      if (i == 6) {
         r += 85;
      }

      if (shadow) {
         r /= 2;
         g /= 2;
         b /= 2;
      }

      return (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
   }

   // fiel: setChatColor original (glColor4f da decomposicao) — 1.21.1: RenderSystem.setShaderColor
   public static void setChatColor(EnumChatFormatting color, boolean shadow, float alpha) {
      int c = getChatColor(color, shadow);
      RenderSystem.setShaderColor((c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, alpha);
   }

   public static void setChatColor(EnumChatFormatting color, boolean shadow) {
      setChatColor(color, shadow, 1.0F);
   }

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

   // fiel: hex para RGB (logica original integral)
   public static float[] hexToRGB(int hex) {
      float r = ((hex & 0xFF0000) >> 16) / 255.0F;
      float g = ((hex & 0xFF00) >> 8) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   // fiel: decompoe hex ARGB em [r, g, b] (usado por TextureHelper.hueShiftTexture)
   public static int[] hexToRGBI(int hex) {
      int r = (hex & 0xFF0000) >> 16;
      int g = (hex & 0xFF00) >> 8;
      int b = hex & 0xFF;
      return new int[]{r, g, b};
   }

   // fiel: setAlpha/getAlpha originais (leem a cor corrente GL e trocam so o alpha) — 1.21.1: RenderSystem.getShaderColor/setShaderColor
   public static void setAlpha(float alpha) {
      Vector4f color = RenderSystem.getShaderColor();
      RenderSystem.setShaderColor(color.x, color.y, color.z, alpha);
   }

   public static float getAlpha() {
      return RenderSystem.getShaderColor().w;
   }

   // fiel: interpola duas cores (lógica original integral)
   public static Vec3 fade(Vec3 from, Vec3 to, float percentage) {
      percentage = Mth.clamp(percentage, 0.0F, 1.0F);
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

   // fiel: startGlScissor original (escala GUI -> framebuffer, y invertido) — 1.21.1: RenderSystem.enableScissor
   public static void startGlScissor(float x, float y, float width, float height) {
      var window = Minecraft.getInstance().getWindow();
      double scaleW = window.getWidth() / (double)window.getGuiScaledWidth();
      double scaleH = window.getHeight() / (double)window.getGuiScaledHeight();
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         if (x < 0.0F) {
            x = 0.0F;
         }

         if (y < 0.0F) {
            y = 0.0F;
         }

         RenderSystem.enableScissor(
            (int)Math.floor(x * scaleW),
            (int)Math.floor(window.getHeight() - (y + height) * scaleH),
            (int)Math.floor((x + width) * scaleW) - (int)Math.floor(x * scaleW),
            (int)Math.floor(window.getHeight() - y * scaleH) - (int)Math.floor(window.getHeight() - (y + height) * scaleH)
         );
      }
   }

   // fiel: endGlScissor original — 1.21.1: RenderSystem.disableScissor
   public static void endGlScissor() {
      RenderSystem.disableScissor();
   }

   // fiel: interpolate original (curr, prev) — NOTA: o parcial do port e ClientRenderHandler.renderTickPartial (renderTick virou gameTime+parcial)
   public static double interpolate(double curr, double prev) {
      return FiskMath.lerp(prev, curr, com.fiskmods.heroes.FiskHeroes.proxy.getRenderTickPartial());
   }

   public static float interpolate(float curr, float prev) {
      return FiskMath.lerp(prev, curr, ClientRenderHandler.renderTickPartial);
   }

   // fiel: faceVec original (yaw/pitch por atan2 sobre o destino) — 1.21.1: overload PoseStack (o original girava a matriz GL imediata); mesma ordem Y-depois-X e mesmos angulos
   public static void faceVec(PoseStack pose, Vec3 src, Vec3 dst) {
      double x = dst.x - src.x;
      double y = dst.y - src.y;
      double z = dst.z - src.z;
      double diff = Math.sqrt(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      pose.mulPose(new Quaternionf().rotateY(-yaw * Mth.DEG_TO_RAD));
      pose.mulPose(new Quaternionf().rotateX(pitch * Mth.DEG_TO_RAD));
   }

   public static void faceVec(PoseStack pose, Vec3 vec) {
      faceVec(pose, Vec3.ZERO, vec);
   }

   // fiel (shape): setupRenderLightning/finishRenderLightning originais (estado GL do passe de raios) — passes reais viram RenderType/vertices nos chamadores (lote hero-render); aqui so o par preservado
   public static void setupRenderLightning() {
   }

   public static void finishRenderLightning() {
   }

   // fiel (shape): setupRenderItemIntoGUI/finishRenderItemIntoGUI originais (iluminacao GUI padrao do 1.7) — sem equivalente no pipeline atual
   public static void setupRenderItemIntoGUI() {
   }

   public static void finishRenderItemIntoGUI() {
   }

   // fiel (shape): setupRenderHero/finishRenderHero originais (blend/alphaFunc/lighting do passe do heroi) — passes reais viram RenderType nos chamadores (lote hero-render)
   public static void setupRenderHero(boolean light) {
   }

   public static void finishRenderHero(boolean light) {
   }

   // fiel: applyRotation original (glRotatef por eixo quando nao-zero) — 1.21.1: overload PoseStack em graus multiplicados pelos fatores
   public static void applyRotation(PoseStack pose, VecMath.Point3f p, float x, float y, float z) {
      if (p.x != 0.0F) {
         pose.mulPose(new Quaternionf().rotateX(p.x * x * Mth.DEG_TO_RAD));
      }

      if (p.y != 0.0F) {
         pose.mulPose(new Quaternionf().rotateY(p.y * y * Mth.DEG_TO_RAD));
      }

      if (p.z != 0.0F) {
         pose.mulPose(new Quaternionf().rotateZ(p.z * z * Mth.DEG_TO_RAD));
      }
   }

   // fiel: applyScale original (glScalef se nao-zero) — 1.21.1: overload PoseStack (cheque de zero inline; o isZero do FiskServerUtils do port e p/ Vector3f joml)
   public static void applyScale(PoseStack pose, VecMath.Point3f p) {
      if (p.x != 0.0F || p.y != 0.0F || p.z != 0.0F) {
         pose.scale(p.x, p.y, p.z);
      }
   }

   // fiel: shortenStringToLength original (largura via FontRenderer + trim com reticencias) — 1.21.1: Font.width/plainSubstrByWidth
   public static String shortenStringToLength(Font fontRenderer, String s, int maxWidth) {
      int width = fontRenderer.width(s);
      return width > maxWidth ? fontRenderer.plainSubstrByWidth(s, maxWidth - fontRenderer.width("...")) + "..." : s;
   }
}
