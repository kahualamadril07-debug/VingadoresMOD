package com.fiskmods.heroes.client.compat.util.vector;

/** Stub fiel de javax.vecmath.Matrix4d (1.7.10). */
public class Matrix4d {
   public double m00, m01, m02, m03;
   public double m10, m11, m12, m13;
   public double m20, m21, m22, m23;
   public double m30, m31, m32, m33;

   public Matrix4d() { this.setIdentity(); }
   public Matrix4d(Matrix4d m) { this.set(m); }
   public void setIdentity() {
      this.m00 = 1.0; this.m11 = 1.0; this.m22 = 1.0; this.m33 = 1.0;
      this.m01 = 0.0; this.m02 = 0.0; this.m03 = 0.0;
      this.m10 = 0.0; this.m12 = 0.0; this.m13 = 0.0;
      this.m20 = 0.0; this.m21 = 0.0; this.m23 = 0.0;
      this.m30 = 0.0; this.m31 = 0.0; this.m32 = 0.0;
   }
   public void set(Matrix4d m) {
      this.m00 = m.m00; this.m01 = m.m01; this.m02 = m.m02; this.m03 = m.m03;
      this.m10 = m.m10; this.m11 = m.m11; this.m12 = m.m12; this.m13 = m.m13;
      this.m20 = m.m20; this.m21 = m.m21; this.m22 = m.m22; this.m23 = m.m23;
      this.m30 = m.m30; this.m31 = m.m31; this.m32 = m.m32; this.m33 = m.m33;
   }
   public void transform(Vector3d v) {
      double x = v.x, y = v.y, z = v.z;
      v.x = this.m00 * x + this.m01 * y + this.m02 * z + this.m03;
      v.y = this.m10 * x + this.m11 * y + this.m12 * z + this.m13;
      v.z = this.m20 * x + this.m21 * y + this.m22 * z + this.m23;
   }
   public void transform(Point3f p) {
      float x = p.x, y = p.y, z = p.z;
      p.x = (float) (this.m00 * x + this.m01 * y + this.m02 * z + this.m03);
      p.y = (float) (this.m10 * x + this.m11 * y + this.m12 * z + this.m13);
      p.z = (float) (this.m20 * x + this.m21 * y + this.m22 * z + this.m23);
   }
   public void rotate(Quat4f q) { }
   public void rotate(Quat4d q) { }
   public void rotate(AxisAngle4d a) { }
   public void translate(double x, double y, double z) { this.m03 += x; this.m13 += y; this.m23 += z; }
   public void translate(Vector3d v) { this.translate(v.x, v.y, v.z); }
   public void scale(double s) { this.m00 *= s; this.m11 *= s; this.m22 *= s; }
   public void mul(Matrix4d m) { }
   public void invert() { }
   public Matrix4d invert(Matrix4d out) { out.set(this); return out; }
   public void transpose() { }
   public void setTranslation(Vector3d v) { this.m03 = v.x; this.m13 = v.y; this.m23 = v.z; }
   public Vector3d getTranslation() { return new Vector3d(this.m03, this.m13, this.m23); }
   public Quat4f getRotation() { return new Quat4f(); }
}
