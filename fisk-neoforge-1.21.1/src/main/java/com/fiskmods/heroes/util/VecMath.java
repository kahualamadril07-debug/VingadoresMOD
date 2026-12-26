package com.fiskmods.heroes.util;

/**
 * Port fiel-adaptado de javax.vecmath (1.7.10): Point2d/Point3f — javax.vecmath não existe no 1.21.1,
 * então os dois pontos usados pelo mod foram portados com a mesma API (getX/getY/getZ/set/scale).
 */
public class VecMath {
   public static class Point2d {
      public double x;
      public double y;

      public Point2d(double x, double y) {
         this.x = x;
         this.y = y;
      }

      public double getX() {
         return this.x;
      }

      public double getY() {
         return this.y;
      }

      public void set(double x, double y) {
         this.x = x;
         this.y = y;
      }

      public void scale(double factor) {
         this.x *= factor;
         this.y *= factor;
      }

      @Override
      public String toString() {
         return "Point2d[" + this.x + ", " + this.y + "]";
      }
   }

   public static class Point3f {
      public float x;
      public float y;
      public float z;

      public Point3f() {
      }

      public Point3f(float x, float y, float z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public Point3f(Point3f p) {
         this.x = p.x;
         this.y = p.y;
         this.z = p.z;
      }

      public Point3f(float[] v) {
         this.set(v);
      }

      public float getX() {
         return this.x;
      }

      public float getY() {
         return this.y;
      }

      public float getZ() {
         return this.z;
      }

      public void set(float x, float y, float z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public void set(Point3f p) {
         this.x = p.x;
         this.y = p.y;
         this.z = p.z;
      }

      public void set(float[] v) {
         this.x = v[0];
         this.y = v[1];
         this.z = v[2];
      }

      public void scale(float factor) {
         this.x *= factor;
         this.y *= factor;
         this.z *= factor;
      }

      @Override
      public String toString() {
         return "Point3f[" + this.x + ", " + this.y + ", " + this.z + "]";
      }
   }

   public static class Point2f {
      public float x;
      public float y;

      public Point2f() {
      }

      public Point2f(float x, float y) {
         this.x = x;
         this.y = y;
      }

      public Point2f(Point2f p) {
         this.x = p.x;
         this.y = p.y;
      }

      public Point2f(float[] v) {
         this.set(v);
      }

      public float getX() {
         return this.x;
      }

      public float getY() {
         return this.y;
      }

      public void set(float x, float y) {
         this.x = x;
         this.y = y;
      }

      public void set(Point2f p) {
         this.x = p.x;
         this.y = p.y;
      }

      public void set(float[] v) {
         this.x = v[0];
         this.y = v[1];
      }

      public void scale(float factor) {
         this.x *= factor;
         this.y *= factor;
      }

      @Override
      public String toString() {
         return "Point2f[" + this.x + ", " + this.y + "]";
      }
   }

   private VecMath() {
   }
}
