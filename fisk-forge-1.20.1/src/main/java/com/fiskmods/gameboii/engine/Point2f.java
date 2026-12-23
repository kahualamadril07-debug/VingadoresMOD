package com.fiskmods.gameboii.engine;

import java.awt.Point;
import java.util.Objects;

public class Point2f {
   public float x;
   public float y;

   public Point2f(float x, float y) {
      this.x = x;
      this.y = y;
   }

   public Point2f() {
      this(0.0F, 0.0F);
   }

   public Point2f(Point p) {
      this(p.x, p.y);
   }

   public Point2f normalize() {
      float l = this.length();
      return l < 1.0E-4F ? new Point2f() : new Point2f(this.x / l, this.y / l);
   }

   public double dot(Point2f p) {
      return this.x * p.x + this.y * p.y;
   }

   public Point2f add(float x, float y) {
      return new Point2f(this.x + x, this.y + y);
   }

   public float distanceToSqr(float x, float y) {
      x -= this.x;
      y -= this.y;
      return x * x + y * y;
   }

   public float distanceToSqr(Point2f p) {
      return this.distanceToSqr(p.x, p.y);
   }

   public float distanceTo(Point2f p) {
      return (float)Math.sqrt(this.distanceToSqr(p));
   }

   public float length() {
      return (float)Math.sqrt(this.x * this.x + this.y * this.y);
   }

   public Point2f getIntermediateWithXValue(Point2f p, float x) {
      float dx = p.x - this.x;
      if (dx * dx < 1.0E-7F) {
         return null;
      }

      float f = (x - this.x) / dx;
      float dy = p.y - this.y;
      return f >= 0.0F && f <= 1.0F ? new Point2f(this.x + dx * f, this.y + dy * f) : null;
   }

   public Point2f getIntermediateWithYValue(Point2f p, float y) {
      float dy = p.y - this.y;
      if (dy * dy < 1.0E-7F) {
         return null;
      }

      float f = (y - this.y) / dy;
      float dx = p.x - this.x;
      return f >= 0.0F && f <= 1.0F ? new Point2f(this.x + dx * f, this.y + dy * f) : null;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.x, this.y);
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      }

      if (!(obj instanceof Point2f)) {
         return false;
      }

      Point2f other = (Point2f)obj;
      return Float.floatToIntBits(this.x) == Float.floatToIntBits(other.x) && Float.floatToIntBits(this.y) == Float.floatToIntBits(other.y);
   }

   @Override
   public String toString() {
      return "(" + this.x + ", " + this.y + ")";
   }
}
