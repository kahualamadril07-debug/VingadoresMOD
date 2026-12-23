package com.fiskmods.heroes.client.compat;

/**
 * Port fiel da WorldRenderer (net.minecraft.client.renderer, 1.7.10) — mesma
 * API delegando a Tessellator (como no original). PORT-PENDENTE(fase 6).
 */
public class WorldRenderer {
   public Tessellator tessellator = Tessellator.instance;

   public void startDrawingQuads() {
      this.tessellator.startDrawingQuads();
   }

   public void startDrawing(int mode) {
      this.tessellator.startDrawing(mode);
   }

   public int draw() {
      return this.tessellator.draw();
   }

   public void addVertex(double x, double y, double z) {
      this.tessellator.addVertex(x, y, z);
   }

   public void addVertexWithUV(double x, double y, double z, double u, double v) {
      this.tessellator.addVertexWithUV(x, y, z, u, v);
   }

   public void setColorRGBA_I(int color, int alpha) {
      this.tessellator.setColorRGBA_I(color, alpha);
   }

   public void setColorRGBA_F(float r, float g, float b, float a) {
      this.tessellator.setColorRGBA_F(r, g, b, a);
   }

   public void setColorRGBA(int r, int g, int b, int a) {
      this.tessellator.setColorRGBA(r, g, b, a);
   }

   public void setColorOpaque_I(int color) {
      this.tessellator.setColorOpaque_I(color);
   }

   public void setColorOpaque_F(float r, float g, float b) {
      this.tessellator.setColorOpaque_F(r, g, b);
   }

   public void setNormal(float x, float y, float z) {
      this.tessellator.setNormal(x, y, z);
   }

   public void setBrightness(int brightness) {
      this.tessellator.setBrightness(brightness);
   }
}
