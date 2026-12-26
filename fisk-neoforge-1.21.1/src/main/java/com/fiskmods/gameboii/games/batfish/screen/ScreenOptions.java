// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.screen.ButtonLayout;
import com.fiskmods.gameboii.graphics.screen.ButtonList;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.graphics.screen.style.Centering;
import com.fiskmods.gameboii.sound.Sound;
import java.awt.Color;
import java.awt.Graphics2D;

public class ScreenOptions extends BatfishScreen {
   private final Screen bottomScreen;
   private final Screen returnScreen = Engine.getScreen();

   public ScreenOptions(Screen bottom) {
      super(STYLE);
      this.bottomScreen = bottom;
   }

   @Override
   public void initScreen() {
      ButtonList.Builder builder = this.buttonList.builder();

      for (Sound.Category category : Sound.Category.values()) {
         builder.slider(category.name, category::getVolume, category::setVolume);
      }

      builder.button("Back", () -> Engine.displayScreen(this.returnScreen))
         .layout(ButtonLayout.spaced(0, 45).andThen(ButtonLayout.offsetLast(0, 20)))
         .center(Centering.X)
         .build(this.width / 2, 140, 400, 40);
      this.buttonList.cycle(-1);
      this.addConsoleButton(ConsoleButtonType.X, "Select", this.buttonList::press);
   }

   @Override
   public void draw(Graphics2D g2d) {
      if (this.bottomScreen != null) {
         this.bottomScreen.draw(g2d);
         g2d.setColor(new Color(0.0F, 0.0F, 0.0F, 0.5F));
         g2d.fillRect(0, 0, this.width, this.height);
      } else {
         this.drawBrickBackground(g2d);
      }

      String s = "Options";
      g2d.setFont(BatfishGraphics.SHOP_TITLE);
      this.fontRenderer.drawStringWithShadow(s, (this.width - this.fontRenderer.getStringWidth(s)) / 2, 70, 16777215, 0);
      super.draw(g2d);
   }
}
