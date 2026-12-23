package com.fiskmods.heroes.pack.accessor;

import com.fiskmods.heroes.mapper.Accessor;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

@Accessor
public class JSVector3 {
   public static final JSVector3 ZERO = new JSVector3.Zero();
   private double x;
   private double y;
   private double z;

   private JSVector3(double x, double y, double z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public static JSVector3 wrap(double x, double y, double z) {
      return new JSVector3(x, y, z);
   }

   public static JSVector3 wrap(Vec3 v) {
      return wrap(v.x, v.y, v.z);
   }

   public double x() {
      return this.x;
   }

   public double y() {
      return this.y;
   }

   public double z() {
      return this.z;
   }

   @Accessor.Desc("Gets a new 2D vector representing the x- and y-components of this vector.")
   public JSVector2 xy() {
      return JSVector2.wrap(this.x, this.y);
   }

   @Accessor.Desc("Gets a new 2D vector representing the x- and z-components of this vector.")
   public JSVector2 xz() {
      return JSVector2.wrap(this.x, this.z);
   }

   @Accessor.Desc("Gets a new 2D vector representing the y- and x-components of this vector.")
   public JSVector2 yx() {
      return JSVector2.wrap(this.y, this.x);
   }

   @Accessor.Desc("Gets a new 2D vector representing the y- and z-components of this vector.")
   public JSVector2 yz() {
      return JSVector2.wrap(this.y, this.z);
   }

   @Accessor.Desc("Gets a new 2D vector representing the z- and x-components of this vector.")
   public JSVector2 zx() {
      return JSVector2.wrap(this.z, this.x);
   }

   @Accessor.Desc("Gets a new 2D vector representing the z- and y-components of this vector.")
   public JSVector2 zy() {
      return JSVector2.wrap(this.z, this.y);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Checks if this vector is equal to the specified x-, y-, and z- components.")
   public boolean equals(double x, double y, double z) {
      return this.x == x && this.y == y && this.z == z;
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Component vector")
   @Accessor.Desc("Checks if this vector is equal to the x-, y-, and z- components of the specified vector.")
   public boolean equals(JSVector3 vector) {
      return this.equals(vector.x, vector.y, vector.z);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Creates a new vector equal to this one plus the specified x-, y-, and z- components.")
   public JSVector3 add(double x, double y, double z) {
      return new JSVector3(this.x + x, this.y + y, this.z + z);
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Component vector")
   @Accessor.Desc("Creates a new vector equal to this one plus the x-, y-, and z- components of the specified vector.")
   public JSVector3 add(JSVector3 vector) {
      return this.add(vector.x, vector.y, vector.z);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Creates a new vector equal to this one minus the specified x-, y-, and z- components.")
   public JSVector3 subtract(double x, double y, double z) {
      return new JSVector3(this.x - x, this.y - y, this.z - z);
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Component vector")
   @Accessor.Desc("Creates a new vector equal to this one plus the x-, y-, and z- components of the specified vector.")
   public JSVector3 subtract(JSVector3 vector) {
      return this.subtract(vector.x, vector.y, vector.z);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the specified x-, y-, and z- factors.")
   public JSVector3 multiply(double x, double y, double z) {
      return new JSVector3(this.x * x, this.y * y, this.z * z);
   }

   @Accessor.ParamNames("factor")
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the specified factor.")
   public JSVector3 multiply(double factor) {
      return this.multiply(factor, factor, factor);
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Component vector")
   @Accessor.Desc("Creates a new vector equal to this one multiplied by the x-, y-, and z- components of the specified vector.")
   public JSVector3 multiply(JSVector3 vector) {
      return this.multiply(vector.x, vector.y, vector.z);
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Other vector")
   @Accessor.Desc("Gets the dot product of this vector and the specified other vector.")
   public double dot(JSVector3 vector) {
      return this.x * vector.x + this.y * vector.y + this.z * vector.z;
   }

   @Accessor.Desc("Creates a new vector equal to this one, but with its length normalized to 1.0. For near-zero lengths, it gets normalized to 0.0 instead.")
   public JSVector3 normalized() {
      double d = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
      return d < 1.0E-4 ? new JSVector3(0.0, 0.0, 0.0) : new JSVector3(this.x / d, this.y / d, this.z / d);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Gets the square of the Euclidean distance between this and the vector of x,y,z components passed in.")
   public double distanceToSqr(double x, double y, double z) {
      double dx = x - this.x;
      double dy = y - this.y;
      double dz = z - this.z;
      return dx * dx + dy * dy + dz * dz;
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Specified vector")
   @Accessor.Desc("Gets the square of the Euclidean distance between this and the specified vector.")
   public double distanceToSqr(JSVector3 vector) {
      return this.distanceToSqr(vector.x, vector.y, vector.z);
   }

   @Accessor.ParamNames({"x", "y", "z"})
   @Accessor.ParamDescs({"X-component", "Y-component", "Z-component"})
   @Accessor.Desc("Gets the Euclidean distance between this and the vector of x,y,z components passed in.")
   public double distanceTo(double x, double y, double z) {
      return Math.sqrt(this.distanceToSqr(x, y, z));
   }

   @Accessor.ParamNames("vector")
   @Accessor.ParamDescs("Specified vector")
   @Accessor.Desc("Gets the Euclidean distance between this and the specified vector.")
   public double distanceTo(JSVector3 vector) {
      return this.distanceTo(vector.x, vector.y, vector.z);
   }

   @Accessor.Desc("Gets the length of the vector, i.e. the Euclidean distance between this vector and (0,0,0) in a coordinate system.")
   public double length() {
      return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
   }

   int[] toIntArray() {
      return new int[]{Mth.floor(this.x), Mth.floor(this.y), Mth.floor(this.z)};
   }

   private static class Zero extends JSVector3 {
      public Zero() {
         super(0.0, 0.0, 0.0);
      }

      @Override
      public double x() {
         return 0.0;
      }

      @Override
      public double y() {
         return 0.0;
      }

      @Override
      public double z() {
         return 0.0;
      }

      @Override
      public JSVector2 xy() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 xz() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 yx() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 yz() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 zx() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector2 zy() {
         return JSVector2.ZERO;
      }

      @Override
      public JSVector3 add(double x, double y, double z) {
         return new JSVector3(x, y, z);
      }

      @Override
      public JSVector3 multiply(double x, double y, double z) {
         return JSVector3.ZERO;
      }

      @Override
      public JSVector3 multiply(double factor) {
         return JSVector3.ZERO;
      }

      @Override
      public JSVector3 multiply(JSVector3 vector) {
         return JSVector3.ZERO;
      }

      @Override
      public double distanceToSqr(double x, double y, double z) {
         return x * x + y * y + z * z;
      }

      @Override
      public double distanceToSqr(JSVector3 vector) {
         return this.distanceToSqr(vector.x, vector.y, vector.z);
      }

      @Override
      public double distanceTo(JSVector3 vector) {
         return vector.length();
      }

      @Override
      public double length() {
         return 0.0;
      }

      @Override
      int[] toIntArray() {
         return new int[]{0, 0, 0};
      }
   }
}
