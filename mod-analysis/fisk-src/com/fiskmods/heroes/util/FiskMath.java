package com.fiskmods.heroes.util;

import com.fiskmods.fsk.FskMath;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import java.util.function.Function;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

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

   public static boolean containsAABB(AxisAlignedBB within, AxisAlignedBB aabb) {
      return aabb.field_72340_a > within.field_72340_a
         && aabb.field_72338_b > within.field_72338_b
         && aabb.field_72339_c > within.field_72339_c
         && aabb.field_72336_d < within.field_72336_d
         && aabb.field_72337_e < within.field_72337_e
         && aabb.field_72334_f < within.field_72334_f;
   }

   public static double getScaledDistance(Vec3 src, Vec3 dst, double radius) {
      return (radius - Math.min(src.func_72438_d(dst), radius)) / radius;
   }

   public static float getScaledDistance(Vec3 src, Vec3 dst, float radius) {
      return (float)getScaledDistance(src, dst, (double)radius);
   }

   public static float animate(float frame, float duration, float frameStart) {
      return (float)FskMath.animate(frame, duration, frameStart);
   }

   public static float animate(float frame, float duration, float frameStart, float fadeIn, float fadeOut) {
      return (float)FskMath.animate(frame, duration, frameStart, fadeIn, fadeOut);
   }

   public static float curveCrests(float f) {
      return (float)FskMath.curveCrests(f);
   }

   public static float curve(float f) {
      return (float)FskMath.curve(f);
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
