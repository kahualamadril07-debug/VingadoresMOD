package com.fiskmods.heroes.client.gui.nodes;

import com.fiskmods.heroes.util.SHRenderHelper;
import java.awt.geom.Rectangle2D.Float;
import com.fiskmods.heroes.client.compat.OpenGlHelper;
import com.fiskmods.heroes.client.compat.Tessellator;
import com.fiskmods.heroes.client.compat.GL11;

public class DynamicButton {
   public final Float bounds = new Float();
   public boolean isHovering;
   public float hover;
   public float prevHover;

   public DynamicButton() {
   }

   public void update() {
      this.prevHover = this.hover;
      this.hover = this.hover + ((this.isHovering ? 1 : 0) - this.hover) / 4.0F;
   }

   public float getHoverTimer() {
      return SHRenderHelper.interpolate(this.hover, this.prevHover);
   }

   public void checkHoverState(int mouseX, int mouseY) {
      this.isHovering = this.bounds.contains(mouseX, mouseY);
   }

   public static void renderButton(float x, float y, float w, float h, float zLevel, int side, int color1, int color2, int alpha1, int alpha2, float timer) {
      Tessellator tessellator = Tessellator.instance;
      float maxX = x + w;
      float maxY = y + h;
      if (side == 0) {
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_I(color1, (int)(alpha1 * timer));
         tessellator.addVertex((x + maxX) / 2.0F, maxY, zLevel);
         tessellator.setColorRGBA_I(color2, (int)(alpha2 * timer));
         tessellator.addVertex(maxX, maxY, zLevel);
         tessellator.setColorRGBA_I(color2, 0);
         tessellator.addVertex((x + maxX) / 2.0F, y, zLevel);
         tessellator.setColorRGBA_I(color2, (int)(alpha2 * timer));
         tessellator.addVertex(x, maxY, zLevel);
         tessellator.draw();
      } else if (side == 1) {
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_I(color1, 0);
         tessellator.addVertex((x + maxX) / 2.0F, maxY, zLevel);
         tessellator.setColorRGBA_I(color2, (int)(alpha2 * timer));
         tessellator.addVertex(maxX, y, zLevel);
         tessellator.setColorRGBA_I(color1, (int)(alpha1 * timer));
         tessellator.addVertex((x + maxX) / 2.0F, y, zLevel);
         tessellator.setColorRGBA_I(color2, (int)(alpha2 * timer));
         tessellator.addVertex(x, y, zLevel);
         tessellator.draw();
      }
   }

   public static void renderButton(float x, float y, float w, float h, float zLevel, int side, int color, float timer) {
      renderButton(x, y, w, h, zLevel, side, color, color, 128, 0, timer);
   }

   public static void renderArrow(float size, float zLevel, int color1, int color2, int alpha1, int alpha2) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawing(6);
      tessellator.setColorRGBA_I(color1, alpha1);
      tessellator.addVertex(0.0, -size, zLevel);
      tessellator.setColorRGBA_I(color2, alpha2);
      tessellator.addVertex(-size, size / 2.0F, zLevel);
      tessellator.addVertex(size, size / 2.0F, zLevel);
      tessellator.draw();
   }

   public static void renderArrow(int color, float zLevel) {
      renderArrow(5.0F, zLevel, color, color, 0, 128);
   }

   public static void setupRender() {
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glShadeModel(7425);
   }

   public static void finishRender() {
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
   }
}
