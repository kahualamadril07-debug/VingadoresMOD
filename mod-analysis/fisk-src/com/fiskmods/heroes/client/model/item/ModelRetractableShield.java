package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.util.MathHelper;

public class ModelRetractableShield extends ModelBase {
   public final int segments;
   public final int center;
   public final int width;
   private final ShapeRenderer[] spine;
   private final ShapeRenderer[][][] sides;

   public ModelRetractableShield(int sideSegments, int spineLength, int spineCenter) {
      this.segments = sideSegments;
      this.center = spineCenter - 1;
      this.width = this.segments * 4 + 2;
      this.spine = new ShapeRenderer[spineLength];
      this.sides = new ShapeRenderer[spineLength][2][this.segments];
      this.field_78090_t = 32;
      this.field_78089_u = 16;

      while (this.field_78090_t < this.width * 2) {
         this.field_78090_t *= 2;
      }

      while (this.field_78089_u < spineLength * 2) {
         this.field_78089_u *= 2;
      }

      for (int i = 0; i < this.spine.length; i++) {
         int y = i < this.center ? -2 : 0;
         this.spine[i] = this.newShape(-1, y, 2, 2, this.segments * 2, i * 2);
         if (i > this.center) {
            this.spine[i - 1].addChild(this.spine[i]);
         } else if (i > 0) {
            this.spine[i].addChild(this.spine[i - 1]);
         }

         for (int side = 0; side < 2; side++) {
            ShapeRenderer prev = this.spine[i];
            int j = side * 2 - 1;

            for (int segment = 0; segment < this.segments; segment++) {
               ShapeRenderer shape = this.newShape(-side * 2, y, 2, 2, this.segments * 2 + j * (segment + 1) * 2, i * 2);
               prev.addChild(shape);
               prev = shape;
               this.sides[i][side][segment] = shape;
            }
         }
      }
   }

   private ShapeRenderer newShape(int x, int y, int w, int h, int u, int v) {
      ShapeRenderer shape = new ShapeRenderer(this);
      shape.startBuildingQuads();
      shape.addVertex(0.0F, y, x + w, u, v);
      shape.addVertex(0.0F, y + h, x + w, u, v + h);
      shape.addVertex(0.0F, y + h, x, u + w, v + h);
      shape.addVertex(0.0F, y, x, u + w, v);
      u += this.width;
      shape.addVertex(0.0F, y + h, x, u + w, v + h);
      shape.addVertex(0.0F, y + h, x + w, u, v + h);
      shape.addVertex(0.0F, y, x + w, u, v);
      shape.addVertex(0.0F, y, x, u + w, v);
      shape.build();
      return shape;
   }

   public void render(float mult, float curveX, float curveZ, float scale) {
      this.setAngles(mult, curveX / (this.spine.length - 2), curveZ / this.segments);
      this.spine[this.center].render(scale);
   }

   public void setAngles(float mult, float curveX, float curveZ) {
      int max = Math.max(this.spine.length - this.center, this.center);

      for (int i = 0; i < this.spine.length; i++) {
         float f = MathHelper.func_76131_a(i < this.center ? mult * max - this.center + i + 1.0F : mult * max - i + this.center, 0.0F, 1.0F);
         float f1 = 1.0F - f;
         if (i != this.center) {
            int j = i < this.center ? -1 : 1;
            this.spine[i].rotationPointY = 2 * j * f + (i == this.center - 1 ? 2 : 0);
            this.spine[i].rotateAngleX = 0.0F;
            if (i != this.center - 1) {
               this.spine[i].rotateAngleZ = -curveX * j * f;
            }
         }

         for (int side = 0; side < 2; side++) {
            int j = side * 2 - 1;

            for (int segment = 0; segment < this.segments; segment++) {
               ShapeRenderer shape = this.sides[i][side][segment];
               shape.rotationPointZ = (segment == 0 ? j : 0) - 2 * j * f;
               shape.rotationPointX = 0.1F * f1;
               shape.rotateAngleY = -curveZ * j * f;
            }
         }
      }
   }
}
