package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Port fiel de ModelRetractableShield (1.7.10): escudo retratil de quads encadeados.
 * NOTA (1.21.1): o render(scale) do ShapeRenderer vira (pose, consumer, 0.0625F,
 * uvScale=1/textura); os chamadores sao os efeitos de heroi (lote render/hero).
 */
public class ModelRetractableShield {
   public final int segments;
   public final int center;
   public final int width;
   private final int texWidth;
   private final int texHeight;
   private final ShapeRenderer[] spine;
   private final ShapeRenderer[][][] sides;

   public ModelRetractableShield(int sideSegments, int spineLength, int spineCenter) {
      this.segments = sideSegments;
      this.center = spineCenter - 1;
      this.width = this.segments * 4 + 2;
      this.spine = new ShapeRenderer[spineLength];
      this.sides = new ShapeRenderer[spineLength][2][this.segments];
      int texW = 32;
      int texH = 16;

      while (texW < this.width * 2) {
         texW *= 2;
      }

      while (texH < spineLength * 2) {
         texH *= 2;
      }

      this.texWidth = texW;
      this.texHeight = texH;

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
      ShapeRenderer shape = new ShapeRenderer(this.texWidth, this.texHeight);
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

   // fiel: render(mult, curveX, curveZ, scale) — o centro renderiza a cadeia inteira
   public void render(PoseStack poseStack, VertexConsumer consumer, float mult, float curveX, float curveZ) {
      this.setAngles(mult, curveX / (this.spine.length - 2), curveZ / this.segments);
      this.spine[this.center].render(poseStack, consumer, 0.0625F, 0.0F, 0.0F, 1.0F / this.texWidth, 1.0F / this.texHeight);
   }

   // fiel: setAngles do original (MathHelper.func_76131_a = clamp)
   public void setAngles(float mult, float curveX, float curveZ) {
      int max = Math.max(this.spine.length - this.center, this.center);

      for (int i = 0; i < this.spine.length; i++) {
         float f = net.minecraft.util.Mth.clamp(i < this.center ? mult * max - this.center + i + 1.0F : mult * max - i + this.center, 0.0F, 1.0F);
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
