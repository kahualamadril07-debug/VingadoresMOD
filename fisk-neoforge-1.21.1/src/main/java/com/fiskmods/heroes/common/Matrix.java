// Port fiel do original 1.7.10 (Fase 6a) - pilha de matrizes dos renders de mocap.
package com.fiskmods.heroes.common;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Stack;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4d;

/**
 * NOTA (1.21.1): javax.vecmath vira JOML (Matrix4d/Quaternionf/Vector3f) e a
 * interface GLProxy 1.7 vira a classe concreta do port — Matrix estende
 * GLProxy (pose dummy ignorada; translate/rotate/scale sobrescritos operam
 * na propria pilha, como os metodos da interface original). Point3f vira
 * Vector3f; AxisAngle4d (getAngle) vira Vector4d (x,y,z,angulo). Angulos de
 * rotate seguem em graus, como no GLProxy original. Os campos m00.. do
 * Matrix4d do JOML embarcado nao sao publicos, entao leitura de elementos
 * (transform/getTranslation/getScale/getRotation) passa por um Matrix4f
 * temporario (precisao float nesses acessores).
 */
public class Matrix extends GLProxy {
   public Stack<Matrix4d> matrixStack = new Stack<>();

   public Matrix() {
      super(new PoseStack());
      Matrix4d matrix = new Matrix4d();
      this.matrixStack.push(matrix);
   }

   public Matrix(Matrix m) {
      super(new PoseStack());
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
      matrix.mul(new Matrix4d().translation(x, y, z));
   }

   @Override
   public void rotate(double angle, double x, double y, double z) {
      Matrix4d matrix = this.matrixStack.peek();
      matrix.mul(new Matrix4d().rotate(new Quaterniond().rotateAxis(angle * (Math.PI / 180.0), x, y, z)));
   }

   public void rotate(Quaternionf quat) {
      this.matrixStack.peek().mul(new Matrix4d().rotate(quat));
   }

   public void rotate(Quaterniond quat) {
      this.matrixStack.peek().mul(new Matrix4d().rotate(quat));
   }

   @Override
   public void scale(double x, double y, double z) {
      this.matrixStack.peek().mul(new Matrix4d().scale(x, y, z));
   }

   private Matrix4f topf() {
      return new Matrix4f(this.matrixStack.peek());
   }

   public void transform(Vector3f point) {
      Matrix4f m = this.topf();
      float x = point.x;
      float y = point.y;
      float z = point.z;
      float nx = m.m00 * x + m.m10 * y + m.m20 * z + m.m30;
      float ny = m.m01 * x + m.m11 * y + m.m21 * z + m.m31;
      float nz = m.m02 * x + m.m12 * y + m.m22 * z + m.m32;
      float nw = m.m03 * x + m.m13 * y + m.m23 * z + m.m33;
      if (nw != 0.0F && nw != 1.0F) {
         nx /= nw;
         ny /= nw;
         nz /= nw;
      }

      point.set(nx, ny, nz);
   }

   public Vector3f getTranslation() {
      Matrix4f m = this.topf();
      return new Vector3f(m.m30, m.m31, m.m32);
   }

   public Quaternionf getRotation() {
      Matrix4f m = this.topf();
      // fiel: extracao do quat do vecmath Matrix4d.get(Quat4f) — normaliza as
      // colunas (remove escala) e escolhe o ramo pelo maior termo.
      // JOML e column-major (m{col}{row}); linhas abaixo ja mapeadas p/ row-major.
      double sx = Math.sqrt(m.m00 * m.m00 + m.m01 * m.m01 + m.m02 * m.m02);
      double sy = Math.sqrt(m.m10 * m.m10 + m.m11 * m.m11 + m.m12 * m.m12);
      double sz = Math.sqrt(m.m20 * m.m20 + m.m21 * m.m21 + m.m22 * m.m22);
      if (sx == 0.0 || sy == 0.0 || sz == 0.0) {
         return new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
      }

      double m00 = m.m00 / sx;
      double m01 = m.m10 / sy;
      double m02 = m.m20 / sz;
      double m10 = m.m01 / sx;
      double m11 = m.m11 / sy;
      double m12 = m.m21 / sz;
      double m20 = m.m02 / sx;
      double m21 = m.m12 / sy;
      double m22 = m.m22 / sz;
      double trace = m00 + m11 + m22;
      Quaternionf q = new Quaternionf();
      if (trace > 0.0) {
         double s = Math.sqrt(trace + 1.0) * 2.0;
         q.w = (float)(0.25 * s);
         q.x = (float)((m21 - m12) / s);
         q.y = (float)((m02 - m20) / s);
         q.z = (float)((m10 - m01) / s);
      } else if (m00 > m11 && m00 > m22) {
         double s = Math.sqrt(1.0 + m00 - m11 - m22) * 2.0;
         q.w = (float)((m21 - m12) / s);
         q.x = (float)(0.25 * s);
         q.y = (float)((m01 + m10) / s);
         q.z = (float)((m02 + m20) / s);
      } else if (m11 > m22) {
         double s = Math.sqrt(1.0 + m11 - m00 - m22) * 2.0;
         q.w = (float)((m02 - m20) / s);
         q.x = (float)((m01 + m10) / s);
         q.y = (float)(0.25 * s);
         q.z = (float)((m12 + m21) / s);
      } else {
         double s = Math.sqrt(1.0 + m22 - m00 - m11) * 2.0;
         q.w = (float)((m10 - m01) / s);
         q.x = (float)((m02 + m20) / s);
         q.y = (float)((m12 + m21) / s);
         q.z = (float)(0.25 * s);
      }

      return q;
   }

   public Vector4d getAngle() {
      Quaternionf q = this.getRotation();
      if (Float.isNaN(q.w)) {
         return new Vector4d(0.0, 0.0, 0.0, 0.0);
      }

      if (q.w > 1.0F) {
         q.normalize();
      }

      double angle = 2.0 * Math.acos(q.w);
      double s = Math.sqrt(1.0F - (double)q.w * q.w);
      if (s >= 1.0E-4) {
         q.x = (float)(q.x / s);
         q.y = (float)(q.y / s);
         q.z = (float)(q.z / s);
      }

      return new Vector4d(q.x, q.y, q.z, angle);
   }

   public Vector3f getScale() {
      Matrix4f matrix = this.topf();
      float x = (float)Math.sqrt(matrix.m00 * matrix.m00 + matrix.m01 * matrix.m01 + matrix.m02 * matrix.m02);
      float y = (float)Math.sqrt(matrix.m10 * matrix.m10 + matrix.m11 * matrix.m11 + matrix.m12 * matrix.m12);
      float z = (float)Math.sqrt(matrix.m20 * matrix.m20 + matrix.m21 * matrix.m21 + matrix.m22 * matrix.m22);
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
      return (this.matrixStack.empty() ? new Vector3f() : this.getTranslation()).toString();
   }
}
