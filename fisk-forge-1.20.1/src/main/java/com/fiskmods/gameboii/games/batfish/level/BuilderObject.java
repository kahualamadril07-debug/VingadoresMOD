package com.fiskmods.gameboii.games.batfish.level();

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

   public BuilderObject(float x, float y, Random random) {
      super(x, y, BatfishPlayer.Skin.BUILDER.width, BatfishPlayer.Skin.BUILDER.height, random);
   }

   @Override
   public void draw(Graphics2D g2d, Screen screen, int x, int y, int screenWidth, int screenHeight, int scale) {
      int srcX = (this.panic ? 2 + this.tickCount / 2 % 2 : this.tickCount / 8 % 2) * this.width;
      int srcY = this.facing ? this.height : 0;
      Draw.image(g2d, BatfishGraphics.builder, x, y, this.width * scale, this.height * scale, srcX, srcY, srcX + this.width, srcY + this.height);
   }

   @Override
   public void onUpdate() {
      if (Batfish.INSTANCE.worldPowerup > 0) {
         this.xo = this.getX();
         this.yo = this.getY();
      } else {
         super.onUpdate();
      }
   }

   @Override
   public void aiStep() {
      if (this.level() != null && Batfish.INSTANCE.player.getY() > this.getY() - 20.0F) {
         this.panic = true;
      }

      if (this.panic) {
         if (this.getX() == this.xo) {
            this.facing = !this.facing;
         }

         this.motionX = this.getDeltaMovement().x + 1 * (this.facing ? -1 : 1);
      }
   }

   @Override
   public boolean canCollideWith(LevelObject obj) {
      return !(obj instanceof BuilderObject) && !(obj instanceof BatfishPlayer);
   }
}
