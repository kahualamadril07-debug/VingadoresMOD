package com.fiskmods.gameboii.level();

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
      if (this.level() != null) {
         float mx = GameboiiMath.clamp(this.getDeltaMovement().x, -0.01F, 0.01F);
         float my = GameboiiMath.clamp(this.getDeltaMovement().y, -0.01F, 0.01F);
         this.move(this.getDeltaMovement().x, this.getDeltaMovement().y);

         for (LevelObject obj : this.level().getIntersectingObjects(this, this.getBoundingBox().addCoord(mx, my))) {
            this.onCollideWith(obj);
            obj.onCollideWith(this);
         }

         if (this.hasGravity()) {
            float f = 0.9F;
            this.motionY = (float)(this.getDeltaMovement().y - 1.5);
            this.getDeltaMovement().x *= f;
            this.getDeltaMovement().y *= f;
         }
      }
   }

   public boolean hasGravity() {
      return true;
   }

   public void move(float x, float y) {
      List<BoundingBox> list = this.level().getCollisions(this, this.getBoundingBox().addCoord(x, y));
      float x1 = x;
      float y1 = y;

      for (BoundingBox element : list) {
         y = element.calculateYOffset(this.getBoundingBox(), y);
      }

      this.getBoundingBox().offset(0.0F, y);

      for (BoundingBox element : list) {
         x = element.calculateXOffset(this.getBoundingBox(), x);
      }

      this.getBoundingBox().offset(x, 0.0F);
      if (this.stepHeight > 0.0F && y1 != y && y1 < 0.0F && x != x1) {
         float x2 = x;
         float y2 = y;
         x = x1;
         y = this.stepHeight;
         BoundingBox bb = this.getBoundingBox().copy();
         list = this.level().getCollisions(this, this.getBoundingBox().addCoord(x, y));

         for (BoundingBox element : list) {
            y = element.calculateYOffset(this.getBoundingBox(), y);
         }

         this.getBoundingBox().offset(0.0F, y);
         x /= 1.3F;

         for (BoundingBox element : list) {
            x = element.calculateXOffset(this.getBoundingBox(), x);
         }

         this.getBoundingBox().offset(x, 0.0F);
         y = -this.stepHeight;

         for (BoundingBox element : list) {
            y = element.calculateYOffset(this.getBoundingBox(), y);
         }

         this.getBoundingBox().offset(0.0F, y);
         if (x2 * x2 >= x * x) {
            x = x2;
            y = y2;
            this.getBoundingBox().setBB(bb);
         }
      }

      this.onGround = y1 != y && y1 < 0.0F;
      this.isCollidedHorizontally = x1 != x;
      this.isCollidedVertically = y1 != y;
      if (Math.abs(this.getBoundingBox().minX - Math.round(this.getBoundingBox().minX)) < 0.001) {
         this.getBoundingBox().minX = Math.round(this.getBoundingBox().minX);
      }

      if (Math.abs(this.getBoundingBox().maxX - Math.round(this.getBoundingBox().maxX)) < 0.001) {
         this.getBoundingBox().maxX = Math.round(this.getBoundingBox().maxX);
      }

      if (Math.abs(this.getBoundingBox().minY - Math.round(this.getBoundingBox().minY)) < 0.001) {
         this.getBoundingBox().minY = Math.round(this.getBoundingBox().minY);
      }

      if (Math.abs(this.getBoundingBox().maxY - Math.round(this.getBoundingBox().maxY)) < 0.001) {
         this.getBoundingBox().maxY = Math.round(this.getBoundingBox().maxY);
      }

      if (x1 != x) {
         this.motionX = 0.0F;
      }

      if (y1 != y) {
         this.motionY = 0.0F;
      }

      this.posX = (this.getBoundingBox().minX + this.getBoundingBox().maxX) / 2.0F;
      this.posY = this.getBoundingBox().maxY;
   }

   public void setPos(float x, float y) {
      this.posX = this.xo = x;
      this.posY = this.yo = y;
      this.refreshDimensions(this.width, this.height);
   }
}
