// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import com.fiskmods.gameboii.level.LivingLevelObject;
import com.fiskmods.gameboii.level.MovingLevelObject;
import java.awt.Graphics2D;

public class SpodermenMask extends MovingLevelObject {
   public SpodermenMask(float x, float y) {
      super(x, y, 3, 4);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      Draw.image(g2d, BatfishGraphics.spodermen_mask, x, y, this.width * scale, this.height * scale);
   }

   @Override
   public void onUpdate() {
      if (Batfish.INSTANCE.worldPowerup > 0) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
      } else {
         if (this.onGround) {
            this.motionX = (float)(this.motionX * 0.8);
         }

         super.onUpdate();
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return !(obj instanceof LivingLevelObject);
   }
}
