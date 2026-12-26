// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.ButtonLayout;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.graphics.screen.style.Centering;
import java.awt.Graphics2D;

public class ScreenMainMenu extends BatfishScreen {
   public ScreenMainMenu() {
      super(STYLE);
   }

   @Override
   public void initScreen() {
      this.buttonList
         .builder()
         .button("Start Game", () -> Engine.displayScreen(new ScreenIngame(true)))
         .button("Shop", () -> Engine.displayScreen(new ScreenShopMain()))
         .button("Options", () -> Engine.displayScreen(new ScreenOptions(null)))
         .button("Quit", Engine.system()::quit)
         .layout(ButtonLayout.spaced(0, 45))
         .center(Centering.X)
         .build(this.width / 2, 184, 400, 40);
      this.addConsoleButton(ConsoleButtonType.X, "Select", this.buttonList::press);
   }

   @Override
   public void draw(Graphics2D g2d) {
      this.drawBrickBackground(g2d);
      Draw.imageCentered(g2d, BatfishGraphics.logo, this.width / 2, 80, 436, 84);
      String s = "Copyright FiskFille 2014";
      g2d.setFont(BatfishGraphics.BUTTON_TEXT);
      this.fontRenderer.drawString(s, this.width - this.fontRenderer.getStringWidth(s) - 15, this.height - 10, 16777215);
      this.drawCoinCount(g2d, this.width / 2 - 180, 151, Batfish.INSTANCE.player.totalCoins, false);
      super.draw(g2d);
   }
}
