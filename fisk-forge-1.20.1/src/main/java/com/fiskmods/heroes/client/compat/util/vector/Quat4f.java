package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Quat4f (1.7.10). */
public class Quat4f {
   public float x, y, z, w;

   public Quat4f() { this(0.0F, 0.0F, 0.0F, 1.0F); }
   public Quat4f(float x, float y, float z, float w) { this.x = x; this.y = y; this.z = z; this.w = w; }
   public void set(float x, float y, float z, float w) { this.x = x; this.y = y; this.z = z; this.w = w; }
   public void normalize() { }
   public void conjugate() { }
   public void mul(Quat4f q) { }
   public void set(Matrix4f m) { }
   public void set(AxisAngle4d a) { }
}
