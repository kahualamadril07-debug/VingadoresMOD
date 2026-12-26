// Port fiel do original 1.7.10 (Fase 5e) - gameboii (jogo Batfish, Java puro).
package com.fiskmods.gameboii.games.batfish.level;

import com.fiskmods.gameboii.games.batfish.Batfish;
import com.fiskmods.gameboii.games.batfish.BatfishGraphics;
import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.level.LevelObject;
import com.fiskmods.gameboii.level.LivingLevelObject;
import java.awt.Graphics2D;
import java.util.Random;

public class BuilderObject extends LivingLevelObject {
   public boolean panic;

   public BuilderObject(float x, float y, Random rand) {
      super(x, y, BatfishPlayer.Skin.BUILDER.width, BatfishPlayer.Skin.BUILDER.height, rand);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int srcX = (this.panic ? 2 + this.ticksExisted / 2 % 2 : this.ticksExisted / 8 % 2) * this.width;
      int srcY = this.facing ? this.height : 0;
      Draw.image(g2d, BatfishGraphics.builder, x, y, this.width * scale, this.height * scale, srcX, srcY, srcX + this.width, srcY + this.height);
   }

   @Override
   public void onUpdate() {
      if (Batfish.INSTANCE.worldPowerup > 0) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
      } else {
         super.onUpdate();
      }
   }

   @Override
   public void onLivingUpdate() {
      if (this.level != null && Batfish.INSTANCE.player.posY > this.posY - 20.0F) {
         this.panic = true;
      }

      if (this.panic) {
         if (this.posX == this.prevPosX) {
            this.facing = !this.facing;
         }

         this.motionX = this.motionX + 1 * (this.facing ? -1 : 1);
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return !(obj instanceof BuilderObject) && !(obj instanceof BatfishPlayer);
   }
}
