package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Matrix4f (1.7.10). */
public class Matrix4f {
   public float m00, m01, m02, m03;
   public float m10, m11, m12, m13;
   public float m20, m21, m22, m23;
   public float m30, m31, m32, m33;

   public Matrix4f() { this.setIdentity(); }
   public Matrix4f(Matrix4f m) { this.set(m); }
   public void setIdentity() {
      this.m00 = 1.0F; this.m11 = 1.0F; this.m22 = 1.0F; this.m33 = 1.0F;
      this.m01 = 0.0F; this.m02 = 0.0F; this.m03 = 0.0F;
      this.m10 = 0.0F; this.m12 = 0.0F; this.m13 = 0.0F;
      this.m20 = 0.0F; this.m21 = 0.0F; this.m23 = 0.0F;
      this.m30 = 0.0F; this.m31 = 0.0F; this.m32 = 0.0F;
   }
   public void set(Matrix4f m) {
      this.m00 = m.m00; this.m01 = m.m01; this.m02 = m.m02; this.m03 = m.m03;
      this.m10 = m.m10; this.m11 = m.m11; this.m12 = m.m12; this.m13 = m.m13;
      this.m20 = m.m20; this.m21 = m.m21; this.m22 = m.m22; this.m23 = m.m23;
      this.m30 = m.m30; this.m31 = m.m31; this.m32 = m.m32; this.m33 = m.m33;
   }
   public void transform(Vector3f v) {
      float x = v.x, y = v.y, z = v.z;
      v.x = this.m00 * x + this.m01 * y + this.m02 * z + this.m03;
      v.y = this.m10 * x + this.m11 * y + this.m12 * z + this.m13;
      v.z = this.m20 * x + this.m21 * y + this.m22 * z + this.m23;
   }
   public void translate(float x, float y, float z) { this.m03 += x; this.m13 += y; this.m23 += z; }
   public void scale(float s) { this.m00 *= s; this.m11 *= s; this.m22 *= s; }
}
