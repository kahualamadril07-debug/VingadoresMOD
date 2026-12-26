// Port fiel do original 1.7.10 (Fase 5c) - bookapi.
package com.fiskmods.bookapi.client.gui;

import com.fiskmods.bookapi.TextAlignment;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Port fiel de AlignedPosition (1.7.10).
 *
 * <p>NOTA (1.21.1): a fila de Runnables com GL imediato vira registros de
 * texto desenhados via GuiGraphics.drawString (sem sombra, como o
 * func_78276_b); o glTranslatef de CENTER/RIGHT vira offset numerico no x.
 * O GuiGraphics e injetado por Paragraph via setGraphics.</p>
 */
public class AlignedPosition {
   public final TextAlignment alignment;
   public final int startX;
   public final int startY;
   private int offsetX;
   private int offsetY;
   private Font font;
   private GuiGraphics graphics;
   private final List<TextPart> renderQueue = new ArrayList<>();

   public AlignedPosition(TextAlignment align, int x, int y) {
      this.alignment = align;
      this.startX = x;
      this.startY = y;
   }

   public void setGraphics(GuiGraphics graphics) {
      this.graphics = graphics;
   }

   public void addText(Font fontRenderer, String s, int color) {
      int x = this.posX();
      int y = this.posY();
      this.font = fontRenderer;
      this.renderQueue.add(new TextPart(s, x, y, color));
      this.offsetX = this.offsetX + fontRenderer.width(s);
   }

   public void drawLine(int maxWidth, List<Runnable> renderList) {
      if (!this.renderQueue.isEmpty()) {
         List<TextPart> list = new ArrayList<>(this.renderQueue);
         this.renderQueue.clear();
         if (this.alignment == TextAlignment.LEFT) {
            for (TextPart part : list) {
               renderList.add(() -> this.graphics.drawString(this.font, part.text, (float) part.x, (float) part.y, part.color, false));
            }
         } else {
            int x = this.alignment == TextAlignment.CENTER ? (maxWidth - this.offsetX) / 2 : maxWidth - this.offsetX;
            for (TextPart part : list) {
               renderList.add(() -> this.graphics.drawString(this.font, part.text, (float) (part.x + x), (float) part.y, part.color, false));
            }
         }
      }
   }

   public void newLine() {
      this.offsetX = 0;
      this.offsetY += 8;
   }

   public int posX() {
      return this.startX + this.offsetX;
   }

   public int posY() {
      return this.startY + this.offsetY;
   }

   public int offsetX() {
      return this.offsetX;
   }

   public int offsetY() {
      return this.offsetY;
   }

   private static class TextPart {
      private final String text;
      private final int x;
      private final int y;
      private final int color;

      TextPart(String text, int x, int y, int color) {
         this.text = text;
         this.x = x;
         this.y = y;
         this.color = color;
      }
   }
}
