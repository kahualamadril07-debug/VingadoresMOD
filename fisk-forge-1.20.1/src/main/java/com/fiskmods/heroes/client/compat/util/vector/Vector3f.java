package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Vector3f (1.7.10). */
public class Vector3f {
   public float x;
   public float y;
   public float z;

   public Vector3f() { this(0.0F, 0.0F, 0.0F); }
   public Vector3f(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
   public float x() { return this.x; }
   public float y() { return this.y; }
   public float z() { return this.z; }
   public void set(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
   public float length() { return (float) Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z); }
   public Vector3f normalize() { float l = this.length(); if (l > 0.00001F) { this.x /= l; this.y /= l; this.z /= l; } return this; }
   public float dot(Vector3f o) { return this.x * o.x + this.y * o.y + this.z * o.z; }
   public Vector3f cross(Vector3f o) { return new Vector3f(this.y * o.z - this.z * o.y, this.z * o.x - this.x * o.z, this.x * o.y - this.y * o.x); }
}
