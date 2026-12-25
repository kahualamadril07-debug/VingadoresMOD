package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Vector3d (1.7.10). */
public class Vector3d {
   public double x, y, z;

   public Vector3d() { this(0.0, 0.0, 0.0); }
   public Vector3d(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
   public Vector3d(Vector3d v) { this(v.x, v.y, v.z); }
   public double x() { return this.x; }
   public double y() { return this.y; }
   public double z() { return this.z; }
   public void set(double x, double y, double z) { this.x = x; this.y = y; this.z = z; }
   public double length() { return Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z); }
   public Vector3d normalize() { double l = this.length(); if (l > 0.00001) { this.x /= l; this.y /= l; this.z /= l; } return this; }
   public double dot(Vector3d o) { return this.x * o.x + this.y * o.y + this.z * o.z; }
   public Vector3d cross(Vector3d o) {
      return new Vector3d(this.y * o.z - this.z * o.y, this.z * o.x - this.x * o.z, this.x * o.y - this.y * o.x);
   }
   public void add(Vector3d v) { this.x += v.x; this.y += v.y; this.z += v.z; }
   public void sub(Vector3d v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; }
   public void scale(double s) { this.x *= s; this.y *= s; this.z *= s; }
}
