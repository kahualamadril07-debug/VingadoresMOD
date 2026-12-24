package com.fiskmods.gameboii.level();

import com.fiskmods.gameboii.graphics.Draw;
import com.fiskmods.gameboii.graphics.screen.Screen;
import com.fiskmods.gameboii.resource.ImageResource;
import java.awt.Graphics2D;
import java.util.Random;

public abstract class LivingLevelObject extends MovingLevelObject {
   public int tickCount;
   public boolean facing;
   public float walkAmount;
   public float walkDelta;

   public LivingLevelObject(float x, float y, int width, int height, Random random) {
      super(x, y + height, width, height);
      if (random != null) {
         this.tickCount = random.nextInt(20);
         this.facing = random.nextBoolean();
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
      this.tickCount++;
      super.onUpdate();
      this.aiStep();
      if (!this.hasGravity()) {
         float f = 0.8F;
         this.getDeltaMovement().x *= f;
         this.getDeltaMovement().y *= f;
      } else if (this.onGround) {
         this.motionX = (float)(this.getDeltaMovement().x * 0.75);
      } else {
         this.motionX = (float)(this.getDeltaMovement().x * 0.8);
      }

      float prev = this.walkAmount;
      this.walkAmount = this.walkAmount + Math.abs(this.xo - this.getX()) / 4.0F;
      this.walkAmount %= 2.0F;
      this.walkDelta = Math.abs(this.walkAmount - prev);
   }

   public abstract void aiStep();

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
