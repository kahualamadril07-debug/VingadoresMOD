// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;

public class WarningTape extends LevelObject {
   public boolean broken;

   public WarningTape(float x, float y) {
      super(x + 13.0F, y + 6.0F, 22, 2);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int i = this.broken ? 1 : 0;
      Draw.image(g2d, BatfishGraphics.warning_tape, x - 2 * scale, y, 26 * scale, 8 * scale, 0, i * 8, 26, i * 8 + 8);
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer && !this.broken) {
         this.broken = true;
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return false;
   }

   @Override
   public int depthPlane() {
      return -2;
   }
}
