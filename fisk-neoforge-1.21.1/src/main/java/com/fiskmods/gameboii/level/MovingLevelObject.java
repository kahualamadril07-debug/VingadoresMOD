// Port fiel do original 1.7.10 (Fase 5d) - gameboii (engine puro, sem dependencias de Minecraft).
package com.fiskmods.gameboii.level;

import com.fiskmods.gameboii.GameboiiMath;
import com.fiskmods.gameboii.engine.BoundingBox;
import java.util.List;

public abstract class MovingLevelObject extends LevelObject {
   public float motionX;
   public float motionY;
   public boolean onGround;
   public boolean isCollidedHorizontally;
   public boolean isCollidedVertically;
   public float stepHeight;

   public MovingLevelObject(float x, float y, int width, int height) {
      super(x, y, width, height);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.level != null) {
         float mx = GameboiiMath.clamp(this.motionX, -0.01F, 0.01F);
         float my = GameboiiMath.clamp(this.motionY, -0.01F, 0.01F);
         this.move(this.motionX, this.motionY);

         for (LevelObject obj : this.level.getIntersectingObjects(this, this.boundingBox.addCoord(mx, my))) {
            this.onCollideWith(obj);
            obj.onCollideWith(this);
         }

         if (this.hasGravity()) {
            float f = 0.9F;
            this.motionY = (float)(this.motionY - 1.5);
            this.motionX *= f;
            this.motionY *= f;
         }
      }
   }

   public boolean hasGravity() {
      return true;
   }

   public void move(float x, float y) {
      List<BoundingBox> list = this.level.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(x, y));
      float x1 = x;
      float y1 = y;

      for (BoundingBox element : list) {
         y = element.calculateYOffset(this.boundingBox, y);
      }

      this.boundingBox.offset(0.0F, y);

      for (BoundingBox element : list) {
         x = element.calculateXOffset(this.boundingBox, x);
      }

      this.boundingBox.offset(x, 0.0F);
      if (this.stepHeight > 0.0F && y1 != y && y1 < 0.0F && x != x1) {
         float x2 = x;
         float y2 = y;
         x = x1;
         y = this.stepHeight;
         BoundingBox bb = this.boundingBox.copy();
         list = this.level.getCollidingBoundingBoxes(this, this.boundingBox.addCoord(x, y));

         for (BoundingBox element : list) {
            y = element.calculateYOffset(this.boundingBox, y);
         }

         this.boundingBox.offset(0.0F, y);
         x /= 1.3F;

         for (BoundingBox element : list) {
            x = element.calculateXOffset(this.boundingBox, x);
         }

         this.boundingBox.offset(x, 0.0F);
         y = -this.stepHeight;

         for (BoundingBox element : list) {
            y = element.calculateYOffset(this.boundingBox, y);
         }

         this.boundingBox.offset(0.0F, y);
         if (x2 * x2 >= x * x) {
            x = x2;
            y = y2;
            this.boundingBox.setBB(bb);
         }
      }

      this.onGround = y1 != y && y1 < 0.0F;
      this.isCollidedHorizontally = x1 != x;
      this.isCollidedVertically = y1 != y;
      if (Math.abs(this.boundingBox.minX - Math.round(this.boundingBox.minX)) < 0.001) {
         this.boundingBox.minX = Math.round(this.boundingBox.minX);
      }

      if (Math.abs(this.boundingBox.maxX - Math.round(this.boundingBox.maxX)) < 0.001) {
         this.boundingBox.maxX = Math.round(this.boundingBox.maxX);
      }

      if (Math.abs(this.boundingBox.minY - Math.round(this.boundingBox.minY)) < 0.001) {
         this.boundingBox.minY = Math.round(this.boundingBox.minY);
      }

      if (Math.abs(this.boundingBox.maxY - Math.round(this.boundingBox.maxY)) < 0.001) {
         this.boundingBox.maxY = Math.round(this.boundingBox.maxY);
      }

      if (x1 != x) {
         this.motionX = 0.0F;
      }

      if (y1 != y) {
         this.motionY = 0.0F;
      }

      this.posX = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0F;
      this.posY = this.boundingBox.maxY;
   }

   public void setPosition(float x, float y) {
      this.posX = this.prevPosX = x;
      this.posY = this.prevPosY = y;
      this.setSize(this.width, this.height);
   }
}
