package com.fiskmods.heroes.client.animation;

import com.fiskmods.heroes.client.compat.GL11;

public interface GLProxy {
   GLProxy RENDER = new GLProxy() {
      @Override
      public void translate(double x, double y, double z) {
         GL11.glTranslated(x, y, z);
      }

      @Override
      public void rotate(double angle, double x, double y, double z) {
         GL11.glRotated(angle, x, y, z);
      }

      @Override
      public void scale(double x, double y, double z) {
         GL11.glScaled(x, y, z);
      }
   };
   GLProxy RENDER_MIRROR_X = new GLProxy() {
      @Override
      public void translate(double x, double y, double z) {
         GL11.glTranslated(-x, y, z);
      }

      @Override
      public void rotate(double angle, double x, double y, double z) {
         GL11.glRotated(angle, x, -y, -z);
      }

      @Override
      public void scale(double x, double y, double z) {
         GL11.glScaled(x, y, z);
      }
   };
   GLProxy NULL = new GLProxy() {
      @Override
      public void translate(double x, double y, double z) {
      }

      @Override
      public void rotate(double angle, double x, double y, double z) {
      }
   };

   void translate(double var1, double var3, double var5);

   void rotate(double var1, double var3, double var5, double var7);

   default void scale(double x, double y, double z) {
   }

   default void scale(double factor) {
      this.scale(factor, factor, factor);
   }
}
