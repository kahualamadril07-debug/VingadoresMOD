// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

import java.awt.Point;
import java.util.Objects;

public class Point2f {
   public float xCoord;
   public float yCoord;

   public Point2f(float x, float y) {
      this.xCoord = x;
      this.yCoord = y;
   }

   public Point2f() {
      this(0.0F, 0.0F);
   }

   public Point2f(Point p) {
      this(p.x, p.y);
   }

   public Point2f normalize() {
      float l = this.length();
      return l < 1.0E-4F ? new Point2f() : new Point2f(this.xCoord / l, this.yCoord / l);
   }

   public double dotProduct(Point2f p) {
      return this.xCoord * p.xCoord + this.yCoord * p.yCoord;
   }

   public Point2f add(float x, float y) {
      return new Point2f(this.xCoord + x, this.yCoord + y);
   }

   public float squareDistanceTo(float x, float y) {
      x -= this.xCoord;
      y -= this.yCoord;
      return x * x + y * y;
   }

   public float squareDistanceTo(Point2f p) {
      return this.squareDistanceTo(p.xCoord, p.yCoord);
   }

   public float distanceTo(Point2f p) {
      return (float)Math.sqrt(this.squareDistanceTo(p));
   }

   public float length() {
      return (float)Math.sqrt(this.xCoord * this.xCoord + this.yCoord * this.yCoord);
   }

   public Point2f getIntermediateWithXValue(Point2f p, float x) {
      float dx = p.xCoord - this.xCoord;
      if (dx * dx < 1.0E-7F) {
         return null;
      }

      float f = (x - this.xCoord) / dx;
      float dy = p.yCoord - this.yCoord;
      return f >= 0.0F && f <= 1.0F ? new Point2f(this.xCoord + dx * f, this.yCoord + dy * f) : null;
   }

   public Point2f getIntermediateWithYValue(Point2f p, float y) {
      float dy = p.yCoord - this.yCoord;
      if (dy * dy < 1.0E-7F) {
         return null;
      }

      float f = (y - this.yCoord) / dy;
      float dx = p.xCoord - this.xCoord;
      return f >= 0.0F && f <= 1.0F ? new Point2f(this.xCoord + dx * f, this.yCoord + dy * f) : null;
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.xCoord, this.yCoord);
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
      return Float.floatToIntBits(this.xCoord) == Float.floatToIntBits(other.xCoord) && Float.floatToIntBits(this.yCoord) == Float.floatToIntBits(other.yCoord);
   }

   @Override
   public String toString() {
      return "(" + this.xCoord + ", " + this.yCoord + ")";
   }
}
