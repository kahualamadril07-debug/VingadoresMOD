package com.fiskmods.heroes.common;

import com.fiskmods.heroes.client.animation.GLProxy;
import java.util.Stack;
import com.fiskmods.heroes.client.compat.util.vector.AxisAngle4d;
import com.fiskmods.heroes.client.compat.util.vector.Matrix4d;
import com.fiskmods.heroes.client.compat.util.vector.Matrix4f;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.util.vector.Quat4d;
import com.fiskmods.heroes.client.compat.util.vector.Quat4f;
import com.fiskmods.heroes.client.compat.util.vector.Vector3d;
import com.fiskmods.heroes.client.compat.util.vector.Vector3f;

public class Matrix implements GLProxy {
   public Stack<Matrix4d> matrixStack = new Stack<>();

   public Matrix() {
      Matrix4d matrix = new Matrix4d();
      matrix.setIdentity();
      this.matrixStack.push(matrix);
   }

   public Matrix(Matrix m) {
      for (int i = 0; i < m.matrixStack.size(); i++) {
         Matrix4d mat = new Matrix4d();
         mat.add(m.matrixStack.get(i));
         this.matrixStack.push(mat);
      }
   }

   public void push() {
      this.matrixStack.push(new Matrix4d(this.matrixStack.peek()));
   }

   public void pop() {
      if (this.matrixStack.size() < 2) {
         throw new StackUnderflowError();
      }

      this.matrixStack.pop();
   }

   @Override
   public void translate(double x, double y, double z) {
      Matrix4d matrix = this.matrixStack.peek();
      Matrix4d translation = new Matrix4d();
      translation.setIdentity();
      translation.setTranslation(new Vector3d(x, y, z));
      matrix.mul(translation);
   }

   @Override
   public void rotate(double angle, double x, double y, double z) {
      Matrix4d matrix = this.matrixStack.peek();
      Matrix4d rotation = new Matrix4d();
      rotation.setIdentity();
      rotation.setRotation(new AxisAngle4d(x, y, z, angle * (Math.PI / 180.0)));
      matrix.mul(rotation);
   }

   public void rotate(Quat4f quat) {
      Matrix4d matrix = this.matrixStack.peek();
      Matrix4d rotation = new Matrix4d();
      rotation.set(quat);
      matrix.mul(rotation);
   }

   public void rotate(Quat4d quat) {
      Matrix4d matrix = this.matrixStack.peek();
      Matrix4d rotation = new Matrix4d();
      rotation.set(quat);
      matrix.mul(rotation);
   }

   @Override
   public void scale(double x, double y, double z) {
      Matrix4d matrix = this.matrixStack.peek();
      Matrix4d scale = new Matrix4d();
      scale.m00 = x;
      scale.m11 = y;
      scale.m22 = z;
      scale.m33 = 1.0;
      matrix.mul(scale);
   }

   public void transform(Point3f point) {
      Matrix4d matrix = this.matrixStack.peek();
      matrix.transform(point);
   }

   public void transform(Vector3f point) {
      Matrix4d matrix = this.matrixStack.peek();
      matrix.transform(point);
   }

   public Point3f getTranslation() {
      Matrix4d matrix = this.matrixStack.peek();
      Point3f translation = new Point3f();
      matrix.transform(translation);
      return translation;
   }

   public Quat4f getRotation() {
      Matrix4d matrix = this.matrixStack.peek();
      Quat4f rotation = new Quat4f();
      matrix.get(rotation);
      return rotation;
   }

   public AxisAngle4d getAngle() {
      Quat4f q = this.getRotation();
      if (Float.isNaN(q.w)) {
         return new AxisAngle4d(0.0, 0.0, 0.0, 0.0);
      }

      if (q.w > 1.0F) {
         q.normalize();
      }

      double angle = 2.0 * Math.acos(q.w);
      double s = Math.sqrt(1.0F - q.w * q.w);
      if (s >= 1.0E-4) {
         q.x = (float)(q.x / s);
         q.y = (float)(q.y / s);
         q.z = (float)(q.z / s);
      }

      return new AxisAngle4d(q.x, q.y, q.z, angle);
   }

   public Vector3f getScale() {
      Matrix4d matrix = this.matrixStack.peek();
      float x = (float)Math.sqrt(matrix.m00 * matrix.m00 + matrix.m10 * matrix.m10 + matrix.m20 * matrix.m20);
      float y = (float)Math.sqrt(matrix.m01 * matrix.m01 + matrix.m11 * matrix.m11 + matrix.m21 * matrix.m21);
      float z = (float)Math.sqrt(matrix.m02 * matrix.m02 + matrix.m12 * matrix.m12 + matrix.m22 * matrix.m22);
      return new Vector3f(x, y, z);
   }

   public void multiply(Matrix matrix) {
      this.matrixStack.peek().mul(matrix.matrixStack.peek());
   }

   public void multiply(Matrix4d matrix) {
      this.matrixStack.peek().mul(matrix);
   }

   public void multiply(Matrix4f matrix) {
      this.matrixStack.peek().mul(new Matrix4d(matrix));
   }

   public void add(Matrix matrix) {
      this.matrixStack.peek().add(matrix.matrixStack.peek());
   }

   public void add(Matrix4d matrix) {
      this.matrixStack.peek().add(matrix);
   }

   public void add(Matrix4f matrix) {
      this.matrixStack.peek().add(new Matrix4d(matrix));
   }

   public void invert() {
      this.matrixStack.peek().invert();
   }

   @Override
   public String toString() {
      return (this.matrixStack.empty() ? new Point3f() : this.getTranslation()).toString();
   }
}
