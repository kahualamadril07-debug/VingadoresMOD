package com.fiskmods.bookapi.client.gui;

import com.fiskmods.bookapi.TextAlignment;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import com.fiskmods.heroes.client.compat.GL11;

public class AlignedPosition {
   public final TextAlignment alignment;
   public final int startX;
   public final int startY;
   private int offsetX;
   private int offsetY;
   private List<Runnable> renderQueue = new ArrayList<>();

   public AlignedPosition(TextAlignment align, int x, int y) {
      this.alignment = align;
      this.startX = x;
      this.startY = y;
   }

   public void addText(Font fontRenderer, String s, int color) {
      int x = this.getX()();
      int y = this.getY()();
      this.renderQueue.add(() -> fontRenderer.drawString(s, x, y, color));
      this.offsetX = this.offsetX + fontRenderer.getStringWidth(s);
   }

   public void drawLine(int maxWidth, List<Runnable> renderList) {
      if (!this.renderQueue.isEmpty()) {
         List<Runnable> list = new ArrayList<>(this.renderQueue);
         this.renderQueue.clear();
         if (this.alignment == TextAlignment.LEFT) {
            renderList.addAll(list);
         } else {
            int x = this.alignment == TextAlignment.CENTER ? (maxWidth - this.offsetX) / 2 : maxWidth - this.offsetX;
            renderList.add(() -> {
               GL11.glPushMatrix();
               GL11.glTranslatef(x, 0.0F, 0.0F);
               list.forEach(Runnable::run);
               GL11.glPopMatrix();
            });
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
}
