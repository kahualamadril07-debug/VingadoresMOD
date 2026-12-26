// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import java.awt.Color;
import java.awt.Graphics2D;

public class ScreenLoading extends BatfishScreen {
   private int topText;
   private int ticks;

   public ScreenLoading() {
      super(STYLE);
   }

   @Override
   public void update() {
      this.ticks++;
      if (this.ticks > 150) {
         Engine.displayScreen(new ScreenMainMenu());
         Batfish.INSTANCE.titleThemeTicks = 0;
      } else if (this.ticks > 20) {
         if (this.ticks < 80) {
            this.topText++;
         } else if (this.ticks == 90) {
            BatfishSounds.coin.play(1.0F, 0.5F);
         }
      } else if (this.ticks == 20) {
         BatfishSounds.scream.play(1.0F, 1.0F);
      }
   }

   @Override
   public void draw(Graphics2D g2d) {
      g2d.setColor(Color.WHITE);
      g2d.fillRect(0, 0, this.width, this.height);
      if (this.topText > 0) {
         g2d.setFont(BatfishGraphics.GAME_OVER);
         int x = this.width / 2;
         int y = this.height / 4;
         String s = "";
         float w = 1.0F - Math.min(Math.max(this.ticks - 80, 0) / 10.0F, 1.0F);
         if (w < 255.0F) {
            int i = 0;
            g2d.setColor(new Color(0.0F, 0.0F, 0.0F, w));

            while (true) {
               if (i >= this.topText || this.fontRenderer.getStringWidth(s + "A") > this.width) {
                  int var10002 = x - this.fontRenderer.getStringWidth(s) / 2;
                  y += 40;
                  g2d.drawString(s, var10002, y);
                  s = "";
                  if (i >= this.topText) {
                     break;
                  }
               }

               s = s + "A";
               i++;
            }
         }

         w = Math.min(Math.max(this.ticks - 90, 0) / 20.0F, 1.0F);
         s = "STUDIOS";
         g2d.setColor(new Color(1.0F, 0.0F, 0.0F, w));
         g2d.drawString(s, x - this.fontRenderer.getStringWidth(s) / 2, this.height / 2);
      }
   }
}
