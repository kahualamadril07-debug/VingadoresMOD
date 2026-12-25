package com.fiskmods.heroes.util;
import net.minecraft.world.phys.Vec3;
/** Port fiel de SHRenderHelper (1.7.10): helpers de render/cores (cliente — fase 4). */
public class SHRenderHelper {
   public static final Vec3 WHITE = new Vec3(1.0, 1.0, 1.0);
   public static final Vec3 RED = new Vec3(1.0, 0.0, 0.0);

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

   // fiel: interpolacao de ticks de render (lógica original)
   public static double interpolate(double prev, double current) {
      return current + (prev - current) * com.fiskmods.heroes.FiskHeroes.proxy.getRenderTickPartial();
   }
}
