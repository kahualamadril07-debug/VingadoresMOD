package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

/** Port fiel de ModelPizza (1.7.10): fatias da pizza por metadata (32x16). */
public class ModelPizza {
   private static final float[][][] VERTICES = new float[][][]{
      {{0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F}},
      {{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F, 0.5F, 0.0F}, {0.5F, 0.5F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.0F}},
      {{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F, 0.5F, 0.0F}, {0.5F, 0.5F, 0.5F, 1.0F, 1.0F, 1.0F, 1.0F, 0.5F}},
      {{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F, 0.5F, 0.0F}, {0.5F, 0.5F, 0.5F, 1.0F, 1.0F, 1.0F}},
      {{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F, 0.5F, 0.0F}},
      {{0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 0.5F, 0.5F, 0.0F}},
      {{0.0F, 0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.5F, 0.0F}},
      {{0.0F, 0.0F, 0.5F, 0.5F, 0.5F, 0.0F}}
   };
   private final ShapeRenderer[] shapes;

   public ModelPizza() {
      this.shapes = new ShapeRenderer[8];

      for (int i = 0; i < this.shapes.length; i++) {
         this.shapes[i] = this.createShape(i);
      }
   }

   private ShapeRenderer createShape(int metadata) {
      ShapeRenderer shape = new ShapeRenderer(32, 16);
      float w = 13.0F;
      float h = 1.0F;

      for (float[] array : VERTICES[metadata]) {
         int mode = array.length == 6 ? 4 : 7;
         shape.startBuilding(mode);

         for (int j = 0; j < array.length; j += 2) {
            shape.addVertex(array[j] * w - w / 2.0F, h, array[j + 1] * w - w / 2.0F, array[j] * w, array[j + 1] * w);
         }

         shape.build();
         shape.startBuilding(mode);

         for (int i = 0; i < array.length; i += 2) {
            int j = i == 0 ? 4 : (i == 4 ? 0 : i);
            shape.addVertex(array[j] * w - w / 2.0F, 0.0F, array[j + 1] * w - w / 2.0F, array[j] * w + w, array[j + 1] * w);
         }

         shape.build();

         for (int i = 0; i < array.length; i += 2) {
            float minU = array[i];
            float maxU = array[i + 1];
            float minV = array[(i + 2) % array.length];
            float maxV = array[(i + 3) % array.length];
            double d = new Vec3(minU, 0.0, maxU).distanceTo(new Vec3(minV, 0.0, maxV));
            float w1 = Math.min((float)d, 1.0F) * w;
            float wOffset = 0.0F;
            boolean cornerMinU = minU == 0.0F || minU == 1.0F;
            boolean cornerMaxU = maxU == 0.0F || maxU == 1.0F;
            boolean cornerMinV = minV == 0.0F || minV == 1.0F;
            boolean cornerMaxV = maxV == 0.0F || maxV == 1.0F;
            if (w1 < w && cornerMinV && cornerMaxV) {
               wOffset = w - w1;
            }

            if ((minU != minV || !cornerMinU) && (maxU != maxV || !cornerMaxU)) {
               wOffset += w;
            }

            shape.startBuildingQuads();
            shape.addVertex(minV * w - w / 2.0F, h, maxV * w - w / 2.0F, w1 + wOffset, w);
            shape.addVertex(minU * w - w / 2.0F, h, maxU * w - w / 2.0F, wOffset, w);
            shape.addVertex(minU * w - w / 2.0F, 0.0F, maxU * w - w / 2.0F, wOffset, w + h);
            shape.addVertex(minV * w - w / 2.0F, 0.0F, maxV * w - w / 2.0F, w1 + wOffset, w + h);
            shape.build();
         }
      }

      return shape;
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int metadata) {
      this.shapes[metadata].render(poseStack, consumer, 0.0625F, 0.0F, 0.0F, 1.0F, 1.0F);
   }
}
