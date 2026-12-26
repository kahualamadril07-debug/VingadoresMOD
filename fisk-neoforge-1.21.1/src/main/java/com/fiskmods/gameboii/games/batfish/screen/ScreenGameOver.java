// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.GameboiiMath;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.games.batfish.level.BatfishPlayer;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.ButtonLayout;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.graphics.screen.style.Centering;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.AffineTransformOp;
import java.awt.image.BufferedImage;

public class ScreenGameOver extends BatfishScreen {
   private final double altitude;
   private final int coinsCollected;
   private int ticks;

   public ScreenGameOver(double posY, int coins) {
      super(STYLE);
      this.altitude = posY / 9.0;
      this.coinsCollected = coins;
   }

   @Override
   public void initScreen() {
      Batfish.INSTANCE.stopTitleTheme();
      if (this.ticks >= 75) {
         this.buttonList.builder().button("Play Again", () -> {
            Engine.displayScreen(new ScreenIngame(false));
            Batfish.INSTANCE.titleThemeTicks = 0;
         }).button("Quit to Title", () -> {
            Engine.displayScreen(null);
            Batfish.INSTANCE.titleThemeTicks = 0;
         }).layout(ButtonLayout.spaced(0, 45)).center(Centering.X).build(this.width / 2, 274, 400, 40);
         this.addConsoleButton(ConsoleButtonType.X, "Select", this.buttonList::press);
      } else {
         BatfishSounds.death.play(1.0F, 1.0F);
      }
   }

   @Override
   public void update() {
      if (++this.ticks == 75) {
         this.onOpenScreen();
      }
   }

   @Override
   public void draw(Graphics2D g2d) {
      g2d.setColor(new Color(5308416));
      g2d.fillRect(0, 0, this.width, this.height);
      BatfishPlayer.Skin skin = Batfish.INSTANCE.player.getSkin();
      BufferedImage image = skin.getResource().get();
      image = image.getSubimage(0, 0, 20, skin.height);
      double scale = 2.0 + Math.log(this.ticks);
      double rot = 40.0;
      if (this.ticks > 18) {
         double d = Math.log(this.ticks - 18);
         rot = 20.0 + d * 2.0;
         scale = 20.0 + d * 2.0;
      } else if (this.ticks > 10) {
         double d = Math.log(this.ticks - 10);
         rot = -40.0 - d * 2.0;
         scale = 12.0 + d * 2.0;
      }

      scale = Math.max(scale, 1.0);
      AffineTransformOp scaleOp = new AffineTransformOp(AffineTransform.getScaleInstance(scale, scale), 1);
      AffineTransformOp rotateOp = new AffineTransformOp(
         AffineTransform.getRotateInstance(Math.toRadians(rot), image.getWidth() / 2.0F * scale, image.getHeight() / 2.0F * scale), 2
      );
      image = rotateOp.filter(scaleOp.filter(image, null), null);
      if (this.ticks > 18) {
         g2d.setComposite(AlphaComposite.getInstance(3, (float)GameboiiMath.clamp(1.0 - Math.log(this.ticks - 18) * 0.2, 0.2, 1.0)));
      }

      g2d.drawImage(image, (this.width - image.getWidth()) / 2, this.height / 5 * 3 - image.getHeight() / 2, image.getWidth(), image.getHeight(), null);
      g2d.setComposite(AlphaComposite.getInstance(3, 1.0F));
      if (this.ticks >= 75) {
         Draw.imageCentered(g2d, BatfishGraphics.game_over, this.width / 2, 100, 452, 80);
         g2d.setFont(BatfishGraphics.BUTTON_TEXT);
         this.fontRenderer.drawString(String.format("You flew %.1f m", this.altitude), this.width / 2 - 200, 230, 16777215);
         this.drawCoinCount(g2d, this.width / 2 - 184, 190, this.coinsCollected, false);
         super.draw(g2d);
      }
   }
}
