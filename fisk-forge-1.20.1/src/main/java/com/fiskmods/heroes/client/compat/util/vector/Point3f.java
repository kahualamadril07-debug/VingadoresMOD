package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Point3f (1.7.10). */
public class Point3f {
   public float x, y, z;

   public Point3f() { this(0.0F, 0.0F, 0.0F); }
   public Point3f(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
   public Point3f(Point3f p) { this(p.x, p.y, p.z); }
   public void set(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
   public float distance(Point3f p) {
      float dx = this.x - p.x, dy = this.y - p.y, dz = this.z - p.z;
      return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
   }
   public void add(Vector3f v) { this.x += v.x; this.y += v.y; this.z += v.z; }
   public void sub(Vector3f v) { this.x -= v.x; this.y -= v.y; this.z -= v.z; }
}
