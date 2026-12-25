package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Quat4d (1.7.10). */
public class Quat4d {
   public double x, y, z, w;

   public Quat4d() { this(0.0, 0.0, 0.0, 1.0); }
   public Quat4d(double x, double y, double z, double w) { this.x = x; this.y = y; this.z = z; this.w = w; }
   public void set(double x, double y, double z, double w) { this.x = x; this.y = y; this.z = z; this.w = w; }
   public void normalize() { }
   public void conjugate() { }
   public void mul(Quat4d q) { }
   public void set(Matrix4d m) { }
   public void set(AxisAngle4d a) { }
}
