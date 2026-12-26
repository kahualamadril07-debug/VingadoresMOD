// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;

public class CoinObject extends LevelObject {
   public CoinObject(float x, float y) {
      super(x, y, 8, 8);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      Draw.image(g2d, BatfishGraphics.coin, x, y, this.width * scale, this.height * scale);
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer && !this.isDead) {
         ((BatfishPlayer)obj).currentCoins++;
         BatfishSounds.coin.play(1.0F, 1.0F);
         this.destroy();
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return false;
   }
}
