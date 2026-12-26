// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.engine;

public class BoundingBox {
   public float minX;
   public float minY;
   public float maxX;
   public float maxY;

   public static BoundingBox getBoundingBox(float minX, float minY, float maxX, float maxY) {
      return new BoundingBox(minX, minY, maxX, maxY);
   }

   protected BoundingBox(float minX, float minY, float maxX, float maxY) {
      this.minX = minX;
      this.minY = minY;
      this.maxX = maxX;
      this.maxY = maxY;
   }

   public BoundingBox setBounds(float minX, float minY, float maxX, float maxY) {
      this.minX = minX;
      this.minY = minY;
      this.maxX = maxX;
      this.maxY = maxY;
      return this;
   }

   public BoundingBox addCoord(float x, float y) {
      float f0 = this.minX;
      float f1 = this.minY;
      float f2 = this.maxX;
      float f3 = this.maxY;
      if (x < 0.0F) {
         f0 += x;
      }

      if (x > 0.0F) {
         f2 += x;
      }

      if (y < 0.0F) {
         f1 += y;
      }

      if (y > 0.0F) {
         f3 += y;
      }

      return getBoundingBox(f0, f1, f2, f3);
   }

   public BoundingBox expand(float x, float y) {
      return getBoundingBox(this.minX - x, this.minY - y, this.maxX + x, this.maxY + y);
   }

   public BoundingBox merge(BoundingBox box) {
      float f0 = Math.min(this.minX, box.minX);
      float f1 = Math.min(this.minY, box.minY);
      float f2 = Math.max(this.maxX, box.maxX);
      float f3 = Math.max(this.maxY, box.maxY);
      return getBoundingBox(f0, f1, f2, f3);
   }

   public BoundingBox getOffsetBoundingBox(float x, float y) {
      return getBoundingBox(this.minX + x, this.minY + y, this.maxX + x, this.maxY + y);
   }

   public boolean intersectsWith(BoundingBox box) {
      return box.maxX > this.minX && box.minX < this.maxX && box.maxY > this.minY && box.minY < this.maxY;
   }

   public BoundingBox offset(float x, float y) {
      this.minX += x;
      this.minY += y;
      this.maxX += x;
      this.maxY += y;
      return this;
   }

   public boolean isPointInside(Point2f p) {
      return p.xCoord > this.minX && p.xCoord < this.maxX && p.yCoord > this.minY && p.yCoord < this.maxY;
   }

   public float getAverageEdgeLength() {
      float f0 = this.maxX - this.minX;
      float f1 = this.maxY - this.minY;
      return (f0 + f1) / 2.0F;
   }

   public BoundingBox contract(float x, float y) {
      return getBoundingBox(this.minX + x, this.minY + y, this.maxY - y, this.maxX - x);
   }

   public BoundingBox copy() {
      return getBoundingBox(this.minX, this.minY, this.maxX, this.maxY);
   }

   public void setBB(BoundingBox box) {
      this.minX = box.minX;
      this.minY = box.minY;
      this.maxX = box.maxX;
      this.maxY = box.maxY;
   }

   public float calculateXOffset(BoundingBox box, float f0) {
      if (box.maxY > this.minY && box.minY < this.maxY) {
         if (f0 > 0.0F && box.maxX <= this.minX) {
            float f1 = this.minX - box.maxX;
            if (f1 < f0) {
               f0 = f1;
            }
         }

         if (f0 < 0.0F && box.minX >= this.maxX) {
            float f1 = this.maxX - box.minX;
            if (f1 > f0) {
               f0 = f1;
            }
         }

         return f0;
      } else {
         return f0;
      }
   }

   public float calculateYOffset(BoundingBox box, float f0) {
      if (box.maxX > this.minX && box.minX < this.maxX) {
         if (f0 > 0.0F && box.maxY <= this.minY) {
            float f1 = this.minY - box.maxY;
            if (f1 < f0) {
               f0 = f1;
            }
         }

         if (f0 < 0.0F && box.minY >= this.maxY) {
            float f1 = this.maxY - box.minY;
            if (f1 > f0) {
               f0 = f1;
            }
         }

         return f0;
      } else {
         return f0;
      }
   }

   public Point2f calculateIntercept(Point2f a, Point2f b) {
      Point2f x0 = a.getIntermediateWithXValue(b, this.minX);
      Point2f x1 = a.getIntermediateWithXValue(b, this.maxX);
      Point2f y0 = a.getIntermediateWithYValue(b, this.minY);
      Point2f y1 = a.getIntermediateWithYValue(b, this.maxY);
      if (!this.isPointInY(x0)) {
         x0 = null;
      }

      if (!this.isPointInY(x1)) {
         x1 = null;
      }

      if (!this.isPointInX(y0)) {
         y0 = null;
      }

      if (!this.isPointInX(y1)) {
         y1 = null;
      }

      Point2f result = null;
      if (x0 != null && (result == null || a.squareDistanceTo(x0) < a.squareDistanceTo(result))) {
         result = x0;
      }

      if (x1 != null && (result == null || a.squareDistanceTo(x1) < a.squareDistanceTo(result))) {
         result = x1;
      }

      if (y0 != null && (result == null || a.squareDistanceTo(y0) < a.squareDistanceTo(result))) {
         result = y0;
      }

      if (y1 != null && (result == null || a.squareDistanceTo(y1) < a.squareDistanceTo(result))) {
         result = y1;
      }

      return result;
   }

   private boolean isPointInY(Point2f p) {
      return p != null && p.yCoord >= this.minY && p.yCoord <= this.maxY;
   }

   private boolean isPointInX(Point2f p) {
      return p != null && p.xCoord >= this.minX && p.xCoord <= this.maxX;
   }

   public Point2f center() {
      return new Point2f((this.minX + this.maxX) / 2.0F, (this.minY + this.maxY) / 2.0F);
   }

   @Override
   public String toString() {
      return "box[" + this.minX + ", " + this.minY + " -> " + this.maxX + ", " + this.maxY + "]";
   }
}
