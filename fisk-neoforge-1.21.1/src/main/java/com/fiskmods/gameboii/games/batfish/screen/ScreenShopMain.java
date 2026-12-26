// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.screen;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.games.batfish.level.BatfishPlayer;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.ConsoleButtonType;
import com.fiskmods.gameboii.graphics.screen.Screen;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

public class ScreenShopMain extends BatfishScreen {
   private final Screen prevScreen;
   public BatfishPlayer.Skin selectedSkin = Batfish.INSTANCE.player.getSkin();

   public ScreenShopMain() {
      super(STYLE);
      this.prevScreen = Batfish.INSTANCE.currentScreen;
   }

   @Override
   public void initScreen() {
      this.addConsoleButton(ConsoleButtonType.X, () -> Batfish.INSTANCE.player.hasSkin(this.selectedSkin) ? "Select" : "Buy", () -> {
         if (Batfish.INSTANCE.player.hasSkin(this.selectedSkin)) {
            Batfish.INSTANCE.player.setSkin(this.selectedSkin);
         } else if (Batfish.INSTANCE.player.unlock(this.selectedSkin)) {
            BatfishSounds.coin.play(1.0F, 1.0F);
         }
      });
      this.addConsoleButton(ConsoleButtonType.Z, "Back", () -> Engine.displayScreen(this.prevScreen));
   }

   @Override
   public void draw(Graphics2D g2d) {
      this.drawBrickBackground(g2d);
      String s = "Shop";
      g2d.setFont(BatfishGraphics.SHOP_TITLE);
      this.fontRenderer.drawStringWithShadow(s, (this.width - this.fontRenderer.getStringWidth(s)) / 2, 50, 16777215, 0);
      BatfishPlayer player = Batfish.INSTANCE.player;
      int srcX1 = 0;
      int srcX2 = srcX1 + 20;

      for (int i = this.selectedSkin.ordinal; i > 0; i--) {
         BatfishPlayer.Skin skin = BatfishPlayer.Skin.SKINS[i - 1];
         Rectangle rect = new Rectangle(this.width / 2 - (this.selectedSkin.ordinal - i + 1) * 80, this.height / 3, 80, 80);
         if (player.isSkinAvailable(skin)) {
            Draw.imageCentered(g2d, skin.getResource(), rect.x, rect.y + (20 - skin.height) * 4, rect.width, rect.height, srcX1, 0, srcX2, 20);
         } else {
            g2d.setColor(Color.BLACK);
            g2d.fillRect(rect.x - rect.width / 2, rect.y + (20 - skin.height) * 4 - rect.height / 2, rect.width, rect.height);
         }

         if (skin == player.getSkin()) {
            g2d.setColor(Color.BLUE);
            g2d.fillRect(rect.x - rect.width / 2, rect.y + rect.height / 2 + 5, rect.width, 5);
         }
      }

      for (int i = this.selectedSkin.ordinal + 1; i < BatfishPlayer.Skin.SKINS.length; i++) {
         BatfishPlayer.Skin skin = BatfishPlayer.Skin.SKINS[i];
         Rectangle rect = new Rectangle(this.width / 2 + (i - this.selectedSkin.ordinal) * 80, this.height / 3, 80, 80);
         if (player.isSkinAvailable(skin)) {
            Draw.imageCentered(g2d, skin.getResource(), rect.x, rect.y + (20 - skin.height) * 4, rect.width, rect.height, srcX1, 0, srcX2, 20);
         } else {
            g2d.setColor(Color.BLACK);
            g2d.fillRect(rect.x - rect.width / 2, rect.y + (20 - skin.height) * 4 - rect.height / 2, rect.width, rect.height);
         }

         if (skin == player.getSkin()) {
            g2d.setColor(Color.BLUE);
            g2d.fillRect(rect.x - rect.width / 2, rect.y + rect.height / 2 + 5, rect.width, 5);
         }
      }

      Draw.imageCentered(
         g2d, this.selectedSkin.getResource(), this.width / 2, this.height / 3 + (20 - this.selectedSkin.height) * 8, 160, 160, srcX1, 0, srcX2, 20
      );
      this.drawCoinCount(g2d, 34, 34, player.totalCoins, false);
      s = this.selectedSkin.name;
      g2d.setFont(BatfishGraphics.DEFAULT);
      this.fontRenderer.drawStringWithShadow(s, (this.width - this.fontRenderer.getStringWidth(s)) / 2, this.height / 3 + 120, 16777215, 0, 1);
      if (!player.hasSkin(this.selectedSkin)) {
         g2d.setFont(BatfishGraphics.DEFAULT);
         this.drawCoinCount(g2d, this.width / 2, this.height / 3 + 165, this.selectedSkin.price, true);
      }

      super.draw(g2d);
   }

   @Override
   public void keyTyped(char character, int keyCode) {
      super.keyTyped(character, keyCode);
      if (keyCode == 37 || keyCode == 65) {
         this.cycleSkin(-1);
      } else if (keyCode == 39 || keyCode == 68) {
         this.cycleSkin(1);
      }
   }

   private void cycleSkin(int offset) {
      int i = this.selectedSkin.ordinal + offset;
      if (i < 0) {
         i = BatfishPlayer.Skin.SKINS.length - 1;
      } else if (i > BatfishPlayer.Skin.SKINS.length - 1) {
         i = 0;
      }

      this.selectedSkin = BatfishPlayer.Skin.SKINS[i];
      if (!Batfish.INSTANCE.player.isSkinAvailable(this.selectedSkin)) {
         this.cycleSkin(offset);
      }
   }
}
