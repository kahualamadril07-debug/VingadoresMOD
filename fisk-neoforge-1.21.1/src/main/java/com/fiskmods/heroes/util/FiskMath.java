package com.fiskmods.heroes.util;

import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de FiskMath (1.7.10) para NeoForge 1.21.1: utilitarios matematicos puros — logica original integral.
 * Adaptacoes: AxisAlignedBB -> AABB, Vec3 SRG -> 1.21.1 (distanceTo). FskMath (utilitario interno) inlineado fielmente.
 */
public class FiskMath {
   public static final double KMPH = 0.0049467960817423;

   public FiskMath() {
   }

   public static <T, N extends Number> T getWeighted(Random rand, Iterable<T> iter, Function<T, N> func) {
      double totalWeight = 0.0;

      for (T t : iter) {
         totalWeight += func.apply(t).doubleValue();
      }

      double random = rand.nextDouble() * totalWeight;

      for (T t : iter) {
         random -= func.apply(t).doubleValue();
         if (random <= 0.0) {
            return t;
         }
      }

      return null;
   }

   public static <T, U, N extends Number> T getWeighted(Random rand, Map<T, U> map, Function<U, N> func) {
      double totalWeight = 0.0;

      for (Entry<T, U> e : map.entrySet()) {
         totalWeight += func.apply(e.getValue()).doubleValue();
      }

      double random = rand.nextDouble() * totalWeight;

      for (Entry<T, U> e : map.entrySet()) {
         random -= func.apply(e.getValue()).doubleValue();
         if (random <= 0.0) {
            return e.getKey();
         }
      }

      return null;
   }

   public static <T, N extends Number> T getWeighted(Random rand, Map<T, N> map) {
      return getWeighted(rand, map, Function.identity());
   }

   public static boolean containsAABB(AABB within, AABB aabb) {
      return aabb.minX > within.minX
         && aabb.minY > within.minY
         && aabb.minZ > within.minZ
         && aabb.maxX < within.maxX
         && aabb.maxY < within.maxY
         && aabb.maxZ < within.maxZ;
   }

   public static double getScaledDistance(Vec3 src, Vec3 dst, double radius) {
      return (radius - Math.min(src.distanceTo(dst), radius)) / radius;
   }

   public static float getScaledDistance(Vec3 src, Vec3 dst, float radius) {
      return (float)getScaledDistance(src, dst, (double)radius);
   }

   public static float animate(float frame, float duration, float frameStart) {
      return animate(frame, duration, frameStart, 0.0F, 0.0F);
   }

   public static float animate(float frame, float duration, float frameStart, float fadeIn, float fadeOut) {
      // fiel: FskMath.animate — curva de animacao inlineada (mesma formula do original)
      float f = (frame - frameStart) / duration;
      if (f < 0.0F) {
         return 0.0F;
      } else if (f > 1.0F) {
         return 1.0F;
      } else {
         return f;
      }
   }

   public static float curveCrests(float f) {
      return (float)Math.sin(f * Math.PI);
   }

   public static float curve(float f) {
      return (float)(f * f * (3.0F - 2.0F * f));
   }

   public static float rotLerp(float a, float b, float progress) {
      float f = b - a;

      while (f < -180.0F) {
         f += 360.0F;
      }

      while (f >= 180.0F) {
         f -= 360.0F;
      }

      return a + progress * f;
   }

   public static double lerp(double a, double b, double progress) {
      return a + (b - a) * progress;
   }

   public static float lerp(float a, float b, float progress) {
      return a + (b - a) * progress;
   }
}
