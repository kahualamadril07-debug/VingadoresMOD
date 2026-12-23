package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import javax.vecmath.Point2f;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

public enum ShapeFormatWireframe implements IShapeFormat {
   INSTANCE;

   private final int[][] vertexMatrix = new int[][]{{0, 1, 3, 2, 0, 4, 6, 2}, {6, 7, 5, 4}, {3, 7}, {1, 5, 0}, {3, 6, 0, 3, 5, 6}};

   ShapeFormatWireframe() {
   }

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, new float[24], f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Point2f, Long> func) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);

         for (int[] aint : this.vertexMatrix) {
            Vec3 prev = null;

            for (int j = 0; j < aint.length; j++) {
               int k = aint[j] * 3;
               Vec3 curr = Vec3.func_72443_a(
                  FiskMath.lerp(MathHelper.func_76126_a(i * f) * f1, entry.data[k], mult) * scale,
                  FiskMath.lerp(MathHelper.func_76134_b(i * f) * f1, entry.data[k + 1], mult) * scale,
                  entry.data[k + 2] * mult * scale
               );
               if (j > 0) {
                  func.accept(prev, curr, entry.size, entry.seed);
               }

               prev = curr;
               i++;
            }
         }
      }
   }

   @Override
   public void render(JsonShape shape, Entity entity, float mult, float ticks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);

         for (int[] aint : this.vertexMatrix) {
            tessellator.func_78371_b(3);

            for (int j : aint) {
               int k = j * 3;
               tessellator.func_78377_a(
                  FiskMath.lerp(MathHelper.func_76126_a(i * f) * f1, entry.data[k], mult),
                  FiskMath.lerp(MathHelper.func_76134_b(i * f) * f1, entry.data[k + 1], mult),
                  entry.data[k + 2] * mult
               );
               i++;
            }

            tessellator.func_78381_a();
         }
      }
   }
}
