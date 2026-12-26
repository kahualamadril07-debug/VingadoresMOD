// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics;

import com.fiskmods.gameboii.graphics.screen.style.TextProvider;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public abstract class AbstractFormattedText<T extends AbstractFormattedText<T>> implements TextProvider {
   private final Color color;
   private final Font font;
   private AbstractFormattedText child;

   public AbstractFormattedText(Color color, Font font) {
      this.color = color;
      this.font = font;
   }

   public AbstractFormattedText(Color color) {
      this(color, null);
   }

   public AbstractFormattedText(Font font) {
      this(null, font);
   }

   public AbstractFormattedText() {
      this(null, null);
   }

   public T add(AbstractFormattedText text) {
      if (this.child != null) {
         this.child.add(text);
      } else {
         this.child = text;
      }

      return (T)this;
   }

   @Override
   public abstract String getText();

   public int getWidth(GameboiiFont fontRenderer) {
      int i = fontRenderer.getStringWidth(this.getText(), this.font);
      if (this.child != null) {
         i += this.child.getWidth(fontRenderer);
      }

      return i;
   }

   public void draw(GameboiiFont fontRenderer, Graphics2D graphics, int x, int y, Color defColor, Font defFont, AbstractFormattedText.DrawFunction func) {
      if (this.color != null) {
         graphics.setColor(this.color);
      } else if (defColor != null) {
         graphics.setColor(defColor);
      }

      if (this.font != null) {
         graphics.setFont(this.font);
      } else if (defFont != null) {
         graphics.setFont(defFont);
      }

      String s = this.getText();
      graphics.drawString(s, x, y);
      if (this.child != null) {
         this.child.draw(fontRenderer, graphics, x + fontRenderer.getStringWidth(s), y, defColor, defFont);
      }
   }

   public void draw(GameboiiFont fontRenderer, Graphics2D graphics, int x, int y, Color defColor, Font defFont) {
      this.draw(fontRenderer, graphics, x, y, defColor, defFont, (s, x1, y1) -> graphics.drawString(s, x1, y1));
   }

   @FunctionalInterface
   public interface DrawFunction {
      void draw(String var1, int var2, int var3);
   }
}
