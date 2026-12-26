// Port fiel do original 1.7.10 (Fase 6a) - pilha de matrizes dos renders de mocap.
package com.fiskmods.heroes.common;

import com.fiskmods.heroes.client.animation.GLProxy;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Stack;
import org.joml.Matrix4d;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4d;

/**
 * NOTA (1.21.1): javax.vecmath vira JOML (Matrix4d/Quaternionf/Vector3f) e a
 * interface GLProxy 1.7 vira a classe concreta do port — Matrix estende
 * GLProxy (pose dummy ignorada; translate/rotate/scale sobrescritos operam
 * na propria pilha, como os metodos da interface original). Point3f vira
 * Vector3f; AxisAngle4d (getAngle) vira Vector4d (x,y,z,angulo). Angulos de
 * rotate seguem em graus, como no GLProxy original. Os campos m00.. do
 * JOML embarcado nao sao publicos, entao a leitura de elementos
 * (transform/getTranslation/getScale/getRotation) usa os metodos
 * transformPosition/transformDirection/getTranslation sobre as colunas
 * da matriz (todas as pilhas do mod sao afins: w=1, sem divisao).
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

   public void transform(Vector3f point) {
      Vector3d result = this.matrixStack.peek().transformPosition(new Vector3d(point.x, point.y, point.z), new Vector3d());
      point.set((float)result.x, (float)result.y, (float)result.z);
   }

   public Vector3f getTranslation() {
      Vector3d translation = this.matrixStack.peek().getTranslation(new Vector3d());
      return new Vector3f((float)translation.x, (float)translation.y, (float)translation.z);
   }

   // coluna i da matriz do topo (base i transformada, com escala inclusa)
   private Vector3d column(int i) {
      Vector3d v = i == 0 ? new Vector3d(1.0, 0.0, 0.0) : i == 1 ? new Vector3d(0.0, 1.0, 0.0) : new Vector3d(0.0, 0.0, 1.0);
      return this.matrixStack.peek().transformDirection(v, new Vector3d());
   }

   public Quaternionf getRotation() {
      // fiel: extracao do quat do vecmath Matrix4d.get(Quat4f) — normaliza as
      // colunas (remove escala) e escolhe o ramo pelo maior termo; os
      // elementos abaixo ja vem mapeados p/ row-major (m{linha}{coluna})
      Vector3d c0 = this.column(0);
      Vector3d c1 = this.column(1);
      Vector3d c2 = this.column(2);
      double sx = c0.length();
      double sy = c1.length();
      double sz = c2.length();
      if (sx == 0.0 || sy == 0.0 || sz == 0.0) {
         return new Quaternionf(0.0F, 0.0F, 0.0F, 1.0F);
      }

      double m00 = c0.x / sx;
      double m01 = c1.x / sy;
      double m02 = c2.x / sz;
      double m10 = c0.y / sx;
      double m11 = c1.y / sy;
      double m12 = c2.y / sz;
      double m20 = c0.z / sx;
      double m21 = c1.z / sy;
      double m22 = c2.z / sz;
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
      float x = (float)this.column(0).length();
      float y = (float)this.column(1).length();
      float z = (float)this.column(2).length();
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
