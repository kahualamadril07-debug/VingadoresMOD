// Port fiel do original 1.7.10 (Fase 6k) - formato WIREFRAME (caixa de 8 vertices).
// NOTA (1.21.1): idem Circles (Tessellator -> BufferBuilder LINES).
package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.VecMath.Point2f;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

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
               Vec3 curr = new Vec3(
                  FiskMath.lerp(Mth.sin(i * f) * f1, entry.data[k], mult) * scale,
                  FiskMath.lerp(Mth.cos(i * f) * f1, entry.data[k + 1], mult) * scale,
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
   public void render(JsonShape shape, Entity entity, float mult, float ticks, PoseStack pose, Vec3 color, float alpha) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);

         for (int[] aint : this.vertexMatrix) {
            BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);
            Vec3 prev = null;

            for (int j : aint) {
               int k = j * 3;
               Vec3 curr = new Vec3(
                  FiskMath.lerp(Mth.sin(i * f) * f1, entry.data[k], mult),
                  FiskMath.lerp(Mth.cos(i * f) * f1, entry.data[k + 1], mult),
                  entry.data[k + 2] * mult
               );
               if (prev != null) {
                  buffer.addVertex(pose.last().pose(), (float)prev.x, (float)prev.y, (float)prev.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
                  buffer.addVertex(pose.last().pose(), (float)curr.x, (float)curr.y, (float)curr.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
               }

               prev = curr;
               i++;
            }

            BufferUploader.drawWithShader(buffer.build());
         }
      }
   }
}
