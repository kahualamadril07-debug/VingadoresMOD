package com.fiskmods.heroes.util;

import com.fiskmods.heroes.common.event.ClientRenderHandler;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.util.Stack;
import javax.vecmath.Point2f;
import javax.vecmath.Point3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.ScaledResolution;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.RenderHelper;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.client.compat.BufferUtils;
import com.fiskmods.heroes.client.compat.GL11;

public class SHRenderHelper {
   protected static Minecraft mc = Minecraft.getMinecraft();
   private static Stack<Point2f> lastBrightness = new Stack<>();
   public static final int FULLBRIGHT = 15728880;
   public static final Vec3 WHITE = Vec3.createVectorHelper(1.0, 1.0, 1.0);
   public static final Vec3 RED = Vec3.createVectorHelper(1.0, 0.0, 0.0);
   public static final Vec3 BLACK = Vec3.createVectorHelper(0.0, 0.0, 0.0);

   public SHRenderHelper() {
   }

   public static void setLighting(int lighting) {
      storeLighting();
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lighting % 65536.0F, lighting / 65536.0F);
   }

   public static void storeLighting() {
      lastBrightness.add(new Point2f(OpenGlHelper.lastBrightnessX, OpenGlHelper.lastBrightnessY));
   }

   public static void resetLighting() {
      Point2f p = lastBrightness.pop();
      if (p != null) {
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, p.x, p.y);
      }
   }

   public static void setGlColor(int color, float alpha) {
      GL11.glColor4f((color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, alpha);
   }

   public static void setGlColor(int color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(Vec3 color, float alpha) {
      GL11.glColor4f((float)color.xCoord, (float)color.yCoord, (float)color.zCoord, alpha);
   }

   public static void setGlColor(Vec3 color) {
      setGlColor(color, 1.0F);
   }

   public static void setGlColor(float[] color, float alpha) {
      GL11.glColor4f(color[0], color[1], color[2], alpha);
   }

   public static void setGlColor(float[] color) {
      setGlColor(color, 1.0F);
   }

   public static void applyColorFromItemStack(ItemStack stack, int pass) {
      setGlColor(stack.getItem().getColorFromItemStack(stack, pass));
   }

   public static int getShadowColor(int hex) {
      return (hex & 16579836) >> 2 | hex & 0xFF000000;
   }

   public static int getHalfShadowColor(int hex) {
      return (hex & 16711422) >> 1 | hex & 0xFF000000;
   }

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

   public static void setChatColor(EnumChatFormatting color, boolean shadow, float alpha) {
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

      GL11.glColor4f((r & 0xFF) / 255.0F, (g & 0xFF) / 255.0F, (b & 0xFF) / 255.0F, alpha);
   }

   public static void setChatColor(EnumChatFormatting color, boolean shadow) {
      setChatColor(color, shadow, 1.0F);
   }

   public static Vec3 getColorFromHex(int hex) {
      float r = (hex >> 16 & 0xFF) / 255.0F;
      float g = (hex >> 8 & 0xFF) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return Vec3.createVectorHelper(r, g, b);
   }

   public static int getHex(Vec3 color) {
      int r = (int)Math.round(color.xCoord * 255.0);
      int g = (int)Math.round(color.yCoord * 255.0);
      int b = (int)Math.round(color.zCoord * 255.0);
      return r << 16 | g << 8 | b;
   }

   public static int getHex(float[] color) {
      int r = Math.round(color[0] * 255.0F);
      int g = Math.round(color[1] * 255.0F);
      int b = Math.round(color[2] * 255.0F);
      return r << 16 | g << 8 | b;
   }

   public static float[] hexToRGB(int hex) {
      float r = ((hex & 0xFF0000) >> 16) / 255.0F;
      float g = ((hex & 0xFF00) >> 8) / 255.0F;
      float b = (hex & 0xFF) / 255.0F;
      return new float[]{r, g, b};
   }

   public static int[] hexToRGBI(int hex) {
      int r = (hex & 0xFF0000) >> 16;
      int g = (hex & 0xFF00) >> 8;
      int b = hex & 0xFF;
      return new int[]{r, g, b};
   }

   public static void setAlpha(float alpha) {
      FloatBuffer buf = BufferUtils.createFloatBuffer(16);
      ((Buffer)buf).rewind();
      GL11.glGetFloat(2816, buf);
      GL11.glColor4f(buf.get(), buf.get(), buf.get(), alpha);
   }

   public static float getAlpha() {
      FloatBuffer buf = BufferUtils.createFloatBuffer(16);
      ((Buffer)buf).rewind();
      GL11.glGetFloat(2816, buf);
      return buf.get(3);
   }

   public static Vec3 fade(Vec3 from, Vec3 to, float percentage) {
      percentage = Mth.clamp_float(percentage, 0.0F, 1.0F);
      if (percentage == 1.0F) {
         return to;
      } else {
         return percentage == 0.0F ? from : Vectors.add(Vectors.multiply(from, 1.0F - percentage), Vectors.multiply(to, percentage));
      }
   }

   public static Vec3 fade(int from, int to, float percentage) {
      if (percentage == 1.0F) {
         return getColorFromHex(to);
      } else {
         return percentage == 0.0F ? getColorFromHex(from) : fade(getColorFromHex(from), getColorFromHex(to), percentage);
      }
   }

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

   public static void startGlScissor(float x, float y, float width, float height) {
      Window reso = new Window(mc, mc.displayWidth, mc.displayHeight);
      double scaleW = mc.displayWidth / reso.getScaledWidth_double();
      double scaleH = mc.displayHeight / reso.getScaledHeight_double();
      if (!(width <= 0.0F) && !(height <= 0.0F)) {
         if (x < 0.0F) {
            x = 0.0F;
         }

         if (y < 0.0F) {
            y = 0.0F;
         }

         GL11.glEnable(3089);
         GL11.glScissor(
            (int)Math.floor(x * scaleW),
            (int)Math.floor(mc.displayHeight - (y + height) * scaleH),
            (int)Math.floor((x + width) * scaleW) - (int)Math.floor(x * scaleW),
            (int)Math.floor(mc.displayHeight - y * scaleH) - (int)Math.floor(mc.displayHeight - (y + height) * scaleH)
         );
      }
   }

   public static void endGlScissor() {
      GL11.glDisable(3089);
   }

   public static double interpolate(double curr, double prev) {
      return FiskMath.lerp(prev, curr, ClientRenderHandler.renderTick);
   }

   public static float interpolate(float curr, float prev) {
      return FiskMath.lerp(prev, curr, ClientRenderHandler.renderTick);
   }

   public static void faceVec(Vec3 src, Vec3 dst) {
      double x = dst.xCoord - src.xCoord;
      double y = dst.yCoord - src.yCoord;
      double z = dst.zCoord - src.zCoord;
      double diff = Mth.sqrt_double(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      GL11.glRotated(-yaw, 0.0, 1.0, 0.0);
      GL11.glRotated(pitch, 1.0, 0.0, 0.0);
   }

   public static void faceVec(Vec3 vec) {
      double x = vec.xCoord;
      double y = vec.yCoord;
      double z = vec.zCoord;
      double diff = Mth.sqrt_double(x * x + z * z);
      float yaw = (float)(Math.atan2(z, x) * 180.0 / Math.PI) - 90.0F;
      float pitch = (float)(-(Math.atan2(y, diff) * 180.0 / Math.PI));
      GL11.glRotated(-yaw, 0.0, 1.0, 0.0);
      GL11.glRotated(pitch, 1.0, 0.0, 0.0);
   }

   public static void setupRenderLightning() {
      GL11.glPushMatrix();
      GL11.glDepthMask(false);
      GL11.glEnable(3042);
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 32772);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glShadeModel(7425);
      setLighting(15728880);
   }

   public static void finishRenderLightning() {
      resetLighting();
      GL11.glBlendFunc(770, 771);
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }

   public static void setupRenderItemIntoGUI() {
      GL11.glEnable(32826);
      GL11.glEnable(2903);
      GL11.glEnable(2896);
      GL11.glEnable(3042);
      RenderHelper.enableGUIStandardItemLighting();
   }

   public static void finishRenderItemIntoGUI() {
      GL11.glDisable(3042);
      GL11.glDisable(2896);
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void setupRenderHero(boolean light) {
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.003921569F);
      GL11.glBlendFunc(770, 771);
      if (light) {
         GL11.glDisable(2896);
         setLighting(15728880);
      }
   }

   public static void finishRenderHero(boolean light) {
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      if (light) {
         GL11.glEnable(2896);
         resetLighting();
      }
   }

   public static void applyRotation(Point3f p, float x, float y, float z) {
      if (p.x != 0.0F) {
         GL11.glRotatef(p.x * x, 1.0F, 0.0F, 0.0F);
      }

      if (p.y != 0.0F) {
         GL11.glRotatef(p.y * y, 0.0F, 1.0F, 0.0F);
      }

      if (p.z != 0.0F) {
         GL11.glRotatef(p.z * z, 0.0F, 0.0F, 1.0F);
      }
   }

   public static void applyScale(Point3f p) {
      if (!FiskServerUtils.isZero(p)) {
         GL11.glScalef(p.x, p.y, p.z);
      }
   }

   public static String shortenStringToLength(Font fontRenderer, String s, int maxWidth) {
      int width = mc.fontRendererObj.getStringWidth(s);
      return width > maxWidth ? mc.fontRendererObj.trimStringToWidth(s, maxWidth - mc.fontRendererObj.getStringWidth("...")) + "..." : s;
   }
}
