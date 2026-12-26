// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.level;

import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.resource.ImageResource;
import java.awt.Graphics2D;
import java.util.Random;

public abstract class LivingLevelObject extends MovingLevelObject {
   public int ticksExisted;
   public boolean facing;
   public float walkAmount;
   public float walkDelta;

   public LivingLevelObject(float x, float y, int width, int height, Random rand) {
      super(x, y + height, width, height);
      if (rand != null) {
         this.ticksExisted = rand.nextInt(20);
         this.facing = rand.nextBoolean();
      }
   }

   public void drawBody(Graphics2D g2d, Screen screen, int x, int y, int scale, ImageResource resource, int frameX, int frameY, int w, int h) {
      int srcX1 = frameX * w;
      int srcY1 = frameY * h;
      int srcX2 = srcX1 + w;
      if (this.facing) {
         int i = srcX1;
         srcX1 = srcX2;
         srcX2 = i;
      }

      x -= (w - this.width) / 2 * scale;
      Draw.image(g2d, resource, x, y, w * scale, h * scale, srcX1, srcY1, srcX2, srcY1 + h);
   }

   @Override
   public void onUpdate() {
      this.ticksExisted++;
      super.onUpdate();
      this.onLivingUpdate();
      if (!this.hasGravity()) {
         float f = 0.8F;
         this.motionX *= f;
         this.motionY *= f;
      } else if (this.onGround) {
         this.motionX = (float)(this.motionX * 0.75);
      } else {
         this.motionX = (float)(this.motionX * 0.8);
      }

      float prev = this.walkAmount;
      this.walkAmount = this.walkAmount + Math.abs(this.prevPosX - this.posX) / 4.0F;
      this.walkAmount %= 2.0F;
      this.walkDelta = Math.abs(this.walkAmount - prev);
   }

   public abstract void onLivingUpdate();

   @Override
   public void move(float x, float y) {
      if (x > 0.0F) {
         this.facing = false;
      } else if (x < 0.0F) {
         this.facing = true;
      }

      super.move(x, y);
   }
}
