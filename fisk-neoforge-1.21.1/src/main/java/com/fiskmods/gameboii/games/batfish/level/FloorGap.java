// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import java.awt.Graphics2D;

public class FloorGap extends LevelObject {
   private final int depthPlane;
   public final boolean isBossFloor;
   public final boolean isWood;

   public FloorGap(float x, float y, int plane, boolean wood, boolean boss) {
      super(x + 13.0F, y - (boss ? 2 : 0), 26, boss ? 4 : 6);
      this.depthPlane = plane;
      this.isBossFloor = boss;
      this.isWood = wood;
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int i = this.depthPlane > 0 ? 0 : 1;
      Draw.image(
         g2d, BatfishGraphics.floors[this.isWood ? 1 : 0], x, y - (this.isBossFloor ? 2 : 0) * scale, this.width * scale, 6 * scale, 0, i * 6, 26, i * 6 + 6
      );
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.isBossFloor && Batfish.INSTANCE.player.boundingBox.minY >= this.boundingBox.minY) {
         Batfish.INSTANCE.player.onBossFloor = true;
      }
   }

   @Override
   public void onCollideWith(LevelObject obj) {
      if (obj instanceof BatfishPlayer && this.canCollideWith(obj)) {
         BatfishPlayer player = (BatfishPlayer)obj;
         player.motionY = player.motionY - (obj.boundingBox.minY - this.boundingBox.maxY);
         player.onBossFloor = true;
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return this.isBossFloor && obj.boundingBox.minY >= this.boundingBox.minY;
   }

   @Override
   public int depthPlane() {
      return this.depthPlane;
   }
}
