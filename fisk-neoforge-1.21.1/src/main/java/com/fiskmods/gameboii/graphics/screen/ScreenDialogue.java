// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.graphics.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.engine.Dialogue;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.style.ScreenStyle;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class ScreenDialogue extends Screen {
   private static final Font TEXT_FONT = new Font("Calibri", 0, 22);
   private static final Font SPEAKER_FONT = new Font("Arial", 1, 22);
   private final Screen prevScreen;
   private final boolean pauseGame;
   private Dialogue currDialogue;
   private boolean isSkippable = true;

   public ScreenDialogue(ScreenStyle style, Dialogue dialogue, boolean pause) {
      super(style);
      this.prevScreen = Engine.getScreen();
      this.currDialogue = dialogue;
      this.pauseGame = pause;
   }

   @Override
   public void initScreen() {
      this.addConsoleButton(ConsoleButtonType.C, "Next", () -> this.cycleDialogue(true));
      this.addConsoleButton(ConsoleButtonType.X, "Back", () -> this.cycleDialogue(false));
      if (this.isSkippable) {
         this.addConsoleButton(ConsoleButtonType.Z, "Exit", () -> Engine.displayScreen(this.prevScreen));
      }
   }

   public void setSkippable(boolean skippable) {
      if (skippable != this.isSkippable) {
         this.isSkippable = skippable;
         this.onOpenScreen();
      }
   }

   private void cycleDialogue(boolean next) {
      if (next) {
         if (this.currDialogue.next() != null) {
            this.currDialogue = this.currDialogue.next();
            this.currDialogue.executeAction(this);
         } else if (!this.isSkippable) {
            Engine.displayScreen(this.prevScreen);
         }
      } else if (this.currDialogue.prev != null) {
         this.currDialogue = this.currDialogue.prev;
         this.currDialogue.executeAction(this);
      }
   }

   @Override
   public void update() {
      if (this.prevScreen != null && !this.pauseGame) {
         this.prevScreen.update();
      }
   }

   @Override
   public void draw(Graphics2D g2d) {
      if (this.prevScreen != null) {
         this.prevScreen.draw(g2d);
      } else {
         this.drawBlank(g2d);
      }

      int b = 2;
      int w = 48;
      int h = g2d.getFontMetrics(TEXT_FONT).getHeight();
      Rectangle r = new Rectangle(0, 20, this.width, w + 24 + 20);
      if (this.currDialogue.text.length > 2) {
         r.height = r.height + (this.currDialogue.text.length - 2) * h;
      }

      g2d.setColor(Color.GRAY);
      g2d.fill(r);
      g2d.setColor(Color.BLACK);
      g2d.fillRect(r.x + b, r.y + b, r.width - b * 2, r.height - b * 2);
      int var7 = 10;
      g2d.setColor(Color.DARK_GRAY);
      g2d.fillRect(r.x + var7, r.y + var7 + 24, w, w);
      Draw.image(g2d, this.currDialogue.speaker.resource.get(), r.x + var7, r.y + var7 + 24, w, w, 5, -2, 15, 8);
      g2d.setFont(SPEAKER_FONT);
      this.fontRenderer.drawString(this.currDialogue.speaker.name, r.x + var7, r.y + var7 + 16, 16777215);

      for (int i = 0; i < this.currDialogue.text.length; i++) {
         this.fontRenderer.drawString(this.currDialogue.text[i], r.x + w + var7 + 10, r.y + var7 + 42 + i * h, Color.WHITE, TEXT_FONT);
      }

      super.draw(g2d);
   }
}
