// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Button;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.graphics.screen.Slider;
import com.fiskmods.gameboii.graphics.screen.style.ButtonStyle;
import com.fiskmods.gameboii.graphics.screen.style.ScreenStyle;
import java.awt.Color;
import java.awt.Graphics2D;
import java.util.Locale;

public abstract class BatfishScreen extends Screen {
   protected static final int BRICK_SIZE = 48;
   public static final ScreenStyle STYLE = ScreenStyle.builder()
      .consoleButtons(BatfishConsoleButtonStyle.INSTANCE)
      .button(
         Button.class,
         ButtonStyle.<Button>bg(() -> BatfishGraphics.buttons, 0, 0, 200, 20)
            .andThen(ButtonStyle.text(BatfishGraphics.BUTTON_TEXT, selected -> selected ? Color.YELLOW : Color.WHITE, 28))
      )
      .button(
         Slider.class,
         ButtonStyle.<Slider>uv(() -> BatfishGraphics.buttons, 0, 40, 200, 20)
            .andThen(ButtonStyle.sliderPeg(() -> BatfishGraphics.buttons, 10, 0, 0, 200, 20))
            .andThen(ButtonStyle.text(BatfishGraphics.BUTTON_TEXT, selected -> selected ? Color.YELLOW : Color.WHITE, 28))
      )
      .build();

   public BatfishScreen(ScreenStyle style) {
      super(style);
   }

   @Override
   public void playButtonPressSound() {
      BatfishSounds.click.play(1.0F, 1.0F);
   }

   public void drawBrickBackground(Graphics2D g2d) {
      for (int x = 0; x < this.width / 48; x++) {
         for (int y = 0; y < this.height / 48; y++) {
            Draw.image(g2d, BatfishGraphics.stone, 48 * x, 48 * y, 48, 48);
         }
      }
   }

   public void drawCoinCount(Graphics2D g2d, int x, int y, int coins, boolean center) {
      g2d.setFont(BatfishGraphics.DEFAULT);
      String s = String.format(Locale.ROOT, "%,d", coins);
      if (center) {
         x -= (27 + this.fontRenderer.getStringWidth(s)) / 2;
         y -= 16;
      }

      this.fontRenderer.drawStringWithShadow(s, x + 25, y + 11, 16764193, 4138752, 2);
      Draw.imageCentered(g2d, BatfishGraphics.coin, x, y, 32, 32);
   }
}
