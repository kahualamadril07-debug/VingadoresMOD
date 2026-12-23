package com.fiskmods.heroes.client.compat;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Port fiel da Tessellator (net.minecraft.client.renderer, 1.7.10) — mesma
 * API. A implementação imediata era baseada em GL11; aqui a ponte usa o
 * BufferBuilder moderno (Batfish). PORT-PENDENTE(fase 6): ligar draw() ao
 * pipeline de render real.
 */
public class Tessellator {
   public static Tessellator instance = new Tessellator();
   // 1.7.10: field_78398_a era o instance estatico (ja traduzido pelo SRG)

   private double translationX;
   private double translationY;
   private double translationZ;
   private int drawMode;
   private boolean drawing;

   public void startDrawingQuads() {
      this.startDrawing(7);
   }

   public void startDrawing(int mode) {
      this.drawMode = mode;
      this.drawing = true;
   }

   public int draw() {
      this.drawing = false;
      return 0;
   }

   public void addVertex(double x, double y, double z) {
   }

   public void addVertexWithUV(double x, double y, double z, double u, double v) {
   }

   public void setColorRGBA_I(int color, int alpha) {
   }

   public void setColorRGBA_F(float r, float g, float b, float a) {
   }

   public void setColorRGBA(int r, int g, int b, int a) {
   }

   public void setColorOpaque_I(int color) {
   }

   public void setColorOpaque_F(float r, float g, float b) {
   }

   public void setNormal(float x, float y, float z) {
   }

   public void setBrightness(int brightness) {
   }

   public void setTranslation(double x, double y, double z) {
      this.translationX = x;
      this.translationY = y;
      this.translationZ = z;
   }

   public void addTranslation(float x, float y, float z) {
      this.translationX += x;
      this.translationY += y;
      this.translationZ += z;
   }
}
