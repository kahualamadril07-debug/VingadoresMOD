// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.screen.ButtonLayout;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.graphics.screen.style.Centering;
import java.awt.Color;
import java.awt.Graphics2D;

public class ScreenPause extends BatfishScreen {
   private final Screen prevScreen;

   public ScreenPause(Screen screen) {
      super(STYLE);
      this.prevScreen = screen;
   }

   @Override
   public void initScreen() {
      this.buttonList
         .builder()
         .button("Resume", () -> Engine.displayScreen(this.prevScreen))
         .button("Shop", () -> Engine.displayScreen(new ScreenShopMain()))
         .button("Options", () -> Engine.displayScreen(new ScreenOptions(this.prevScreen)))
         .button("Quit to Title", () -> {
            Batfish.INSTANCE.player.reset();
            Engine.displayScreen(null);
         })
         .layout(ButtonLayout.spaced(0, 45).andThen(ButtonLayout.offsetLast(0, 20)))
         .center(Centering.X)
         .build(this.width / 2, 140, 400, 40);
      this.addConsoleButton(ConsoleButtonType.X, "Select", this.buttonList::press);
   }

   @Override
   public void draw(Graphics2D g2d) {
      if (this.prevScreen != null) {
         this.prevScreen.draw(g2d);
         g2d.setColor(new Color(0.0F, 0.0F, 0.0F, 0.5F));
         g2d.fillRect(0, 0, this.width, this.height);
      } else {
         this.drawBrickBackground(g2d);
      }

      String s = "Paused";
      g2d.setFont(BatfishGraphics.SHOP_TITLE);
      this.fontRenderer.drawStringWithShadow(s, (this.width - this.fontRenderer.getStringWidth(s)) / 2, 70, 16777215, 0);
      super.draw(g2d);
   }
}
