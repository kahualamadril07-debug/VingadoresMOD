package com.fiskmods.gameboii.level();

import com.fiskmods.gameboii.engine.BoundingBox;
import com.fiskmods.gameboii.graphics.screen.Screen;
import java.awt.Graphics2D;
import java.util.List;

public abstract class LevelObject {
   public BoundingBox boundingBox;
   public Level level;
   public int width;
   public int height;
   public float posX;
   public float posY;
   public float xo;
   public float yo;
   public boolean isDead;

   public LevelObject(float x, float y, int width, int height) {
      this.posX = this.xo = x;
      this.posY = this.yo = y;
      this.refreshDimensions(width, height);
   }

   public abstract void draw(Graphics2D var1, Screen var2, int var3, int var4, int var5, int var6, int var7);

   public final boolean tick() {
      if (this.isDead) {
         return true;
      }

      this.onUpdate();
      return false;
   }

   public void onUpdate() {
      this.xo = this.getX();
      this.yo = this.getY();
   }

   public void onCollideWith(LevelObject obj) {
   }

   public boolean canCollideWith(LevelObject obj) {
      return true;
   }

   public void addCollisionBoxes(List<BoundingBox> list, BoundingBox colliding) {
      this.addCollisionBox(this.getBoundingBox(), list, colliding);
   }

   protected void addCollisionBox(BoundingBox box, List<BoundingBox> list, BoundingBox colliding) {
      if (colliding == null || box.intersectsWith(colliding)) {
         list.add(box);
      }
   }

   public static boolean canObjectsCollide(LevelObject o1, LevelObject o2) {
      return o1 != o2 && o1.canCollideWith(o2) && o2.canCollideWith(o1);
   }

   public int depthPlane() {
      return 0;
   }

   public void destroy() {
      this.isDead = true;
   }

   public void refreshDimensions(int w, int h) {
      this.boundingBox = BoundingBox.getBoundingBox(-w / 2, -h, w / 2, 0.0F);
      this.getBoundingBox().offset(this.getX(), this.getY());
      this.width = w;
      this.height = h;
   }

   public void onAttacked(LevelObject source) {
   }

   public float distanceToSq(float x, float y) {
      x -= this.getX();
      y -= this.getY();
      return x * x + y * y;
   }

   public float distanceTo(float x, float y) {
      return (float)Math.sqrt(this.distanceToSq(x, y));
   }
}
