package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Vector4f (1.7.10). */
public class Vector4f {
   public float x;
   public float y;
   public float z;
   public float w;

   public Vector4f() { this(0.0F, 0.0F, 0.0F, 1.0F); }
   public Vector4f(float x, float y, float z, float w) { this.x = x; this.y = y; this.z = z; this.w = w; }
   public float x() { return this.x; }
   public float y() { return this.y; }
   public float z() { return this.z; }
   public float w() { return this.w; }
   public void set(float x, float y, float z, float w) { this.x = x; this.y = y; this.z = z; this.w = w; }
}
