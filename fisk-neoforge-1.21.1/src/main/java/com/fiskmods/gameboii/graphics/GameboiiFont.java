// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

public class GameboiiFont {
   private final Graphics2D graphics;

   public GameboiiFont(Graphics2D g2d) {
      this.graphics = g2d;
   }

   public void drawString(AbstractFormattedText<?> text, int x, int y, Color color, Font font) {
      text.draw(this, this.graphics, x, y, color, font);
   }

   public void drawString(String text, int x, int y, int color) {
      this.graphics.setColor(new Color(color));
      this.graphics.drawString(text, x, y);
   }

   public void drawStringWithShadow(String text, int x, int y, int foregroundColor, int backgroundColor, int borderSize) {
      this.graphics.setColor(new Color(backgroundColor));
      this.graphics.drawString(text, x + borderSize, y);
      this.graphics.drawString(text, x - borderSize, y);
      this.graphics.drawString(text, x, y + borderSize);
      this.graphics.drawString(text, x, y - borderSize);
      this.drawString(text, x, y, foregroundColor);
   }

   public void drawStringWithShadow(String text, int x, int y, int foregroundColor, int backgroundColor) {
      this.drawStringWithShadow(text, x, y, foregroundColor, backgroundColor, 1);
   }

   public int getStringWidth(String text, Font font) {
      FontMetrics fm = this.graphics.getFontMetrics(font != null ? font : this.graphics.getFont());
      Rectangle2D rect = fm.getStringBounds(text, this.graphics);
      return (int)rect.getWidth();
   }

   public int getStringWidth(String text) {
      return this.getStringWidth(text, null);
   }
}
