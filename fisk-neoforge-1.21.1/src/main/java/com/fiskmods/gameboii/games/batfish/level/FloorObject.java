// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.Engine;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.games.batfish.BatfishSounds;
import com.fiskmods.gameboii.games.batfish.screen.ScreenGameOver;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;

public class FloorObject extends LevelObject {
   public final boolean isBossFloor;
   public final boolean isWood;

   public FloorObject(float x, float y, int width, boolean wood, boolean boss) {
      super(x + width / 2, y, width, 6);
      this.isBossFloor = boss;
      this.isWood = wood;
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      for (int i = 0; i < this.width; i += 26) {
         int w = Math.min(26, this.width - i);
         Draw.image(g2d, BatfishGraphics.floors[this.isWood ? 1 : 0], x + i * scale, y, w * scale, 6 * scale, 0, 12, w, 18);
      }
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer && obj.boundingBox.maxY <= this.boundingBox.minY) {
         BatfishPlayer player = (BatfishPlayer)obj;
         if (!player.isInvulnerable()) {
            boolean blade = player.hasPowerup(PowerupObject.Type.BLADE);
            boolean bomb = player.hasPowerup(PowerupObject.Type.BOMB);
            if (!this.isBossFloor && (blade && this.isWood || bomb)) {
               if (blade && this.isWood) {
                  BatfishSounds.woodbreak.play(1.0F, 1.0F);
                  player.getPowerup(PowerupObject.Type.BLADE).time--;
               } else {
                  BatfishSounds.explode.play(1.0F, 1.0F);
                  player.getPowerup(PowerupObject.Type.BOMB).time--;
               }

               this.destroy();
               float left = this.posX - this.width / 2;
               float right = this.posX + this.width / 2;
               float mid = obj.posX;
               int i = 13;
               this.level.addObject(new FloorObject(left, this.posY, (int)Math.ceil(mid - left - i), this.isWood, this.isBossFloor));
               this.level.addObject(new FloorObject(mid + i, this.posY, (int)Math.ceil(right - mid - i), this.isWood, this.isBossFloor));
               this.level.addObject(new FloorGap(mid - i, this.posY, -1, this.isWood, this.isBossFloor));
               this.level.addObject(new FloorGap(mid - i, this.posY, 1, this.isWood, this.isBossFloor));
            } else {
               Engine.displayScreen(new ScreenGameOver(player.posY, player.currentCoins));
               player.reset();
            }
         }
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return true;
   }

   @Override
   public int depthPlane() {
      return 1;
   }
}
