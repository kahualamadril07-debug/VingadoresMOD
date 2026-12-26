// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;

public class SupportBeam extends LevelObject {
   public SupportBeam(float x, float y) {
      super(x, y, 10, 160);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      for (int h = 0; h < this.height; h += 16) {
         Draw.image(g2d, BatfishGraphics.support_beam, x, y + h * scale, this.width * scale, Math.min(16, this.height - h) * scale);
      }
   }
}
