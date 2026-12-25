package com.fiskmods.heroes.client.model.shape;

import com.fiskmods.heroes.util.Vectors;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.util.vector.Point3f;
import com.fiskmods.heroes.client.compat.Tessellator;

public class ShapeFactory {
   private static List<ShapeFactory.Vert> vertices = new ArrayList<>();
   private static int mode = -1;
   private static boolean normals;

   public ShapeFactory() {
   }

   public static void enableNormals(boolean flag) {
      normals = flag;
   }

   public static void startDrawing(int m) {
      mode = m;
      normals = false;
      vertices.clear();
   }

   public static void startDrawingQuads() {
      startDrawing(7);
   }

   public static int copy(int length) {
      new ArrayList<>(vertices.subList(vertices.size() - length, vertices.size())).forEach(t -> vertices.add(t.copy()));
      return length;
   }

   public static int copy() {
      return copy(size());
   }

   public static void flip(int length) {
      int lim = mode == 7 ? 4 : 3;

      for (int i = vertices.size() - length + 2; i < vertices.size(); i += lim) {
         ShapeFactory.Vert v = vertices.get(i - 2);
         vertices.set(i - 2, vertices.get(i));
         vertices.set(i, v);
      }
   }

   public static void apply(Consumer<ShapeFactory.Vert> func, int length) {
      vertices.subList(vertices.size() - length, vertices.size()).forEach(func::accept);
   }

   public static void addUV(int length, float u, float v) {
      apply(t -> addUV(t, u, v), length);
   }

   public static void addUV(ShapeFactory.Vert vert, float u, float v) {
      if (vert instanceof ShapeFactory.VertUV) {
         ShapeFactory.VertUV uv = (ShapeFactory.VertUV)vert;
         ShapeFactory.VertUV var4 = uv;
         var4.u = var4.u + u;
         var4 = uv;
         var4.v = var4.v + v;
      }
   }

   public static int size() {
      return vertices.size();
   }

   public static void draw() {
      if (mode < 0) {
         throw new IllegalStateException("Not tesselating!");
      }

      Tessellator.instance.startDrawing(mode);
      int lim = mode == 7 ? 4 : 3;

      for (int i = 0; i < vertices.size(); i += lim) {
         Point3f n = Vectors.computeNormals(vertices.get(i), vertices.get(i + 1), vertices.get(i + 2));
         Tessellator.instance.setNormal(n.x, n.y, n.z);

         for (int j = 0; j < lim; j++) {
            vertices.get(i + j).draw();
         }
      }

      Tessellator.instance.draw();
      vertices.clear();
      mode = -1;
   }

   public static Point3f addVertex(float x, float y, float z) {
      ShapeFactory.Vert vert = new ShapeFactory.Vert(x, y, z);
      vertices.add(vert);
      return vert;
   }

   public static Point3f addVertexWithUV(float x, float y, float z, float u, float v) {
      ShapeFactory.Vert vert = new ShapeFactory.VertUV(x, y, z, u, v);
      vertices.add(vert);
      return vert;
   }

   public static class Vert extends Point3f {
      public Vert(float x, float y, float z) {
         super(x, y, z);
      }

      public ShapeFactory.Vert copy() {
         return this;
      }

      public void draw() {
         Tessellator.instance.addVertex(this.x, this.y, this.z);
      }
   }

   private static class VertUV extends ShapeFactory.Vert {
      private float u;
      private float v;

      public VertUV(float x, float y, float z, float u, float v) {
         super(x, y, z);
         this.u = u;
         this.v = v;
      }

      @Override
      public ShapeFactory.Vert copy() {
         return new ShapeFactory.VertUV(this.x, this.y, this.z, this.u, this.v);
      }

      @Override
      public void draw() {
         Tessellator.instance.addVertexWithUV(this.x, this.y, this.z, this.u, this.v);
      }
   }
}
