package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Tuple2f / Vector2f (1.7.10). */
public class Vector2f {
   public float x;
   public float y;

   public Vector2f() { this(0.0F, 0.0F); }
   public Vector2f(float x, float y) { this.x = x; this.y = y; }
   public float x() { return this.x; }
   public float y() { return this.y; }
   public void set(float x, float y) { this.x = x; this.y = y; }
}
