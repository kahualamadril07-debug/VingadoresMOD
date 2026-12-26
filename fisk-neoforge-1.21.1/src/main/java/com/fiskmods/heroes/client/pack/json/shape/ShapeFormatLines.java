// Port fiel do original 1.7.10 (Fase 6k) - formato LINES (polilinhas livres).
// NOTA (1.21.1): idem Circles (Tessellator -> BufferBuilder LINES);
// readArray de tamanho livre via defValue vazio (overload do port).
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
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public enum ShapeFormatLines implements IShapeFormat {
   INSTANCE;

   ShapeFormatLines() {
   }

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, new float[0], f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Point2f, Long> func) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);
         Vec3 prev = null;

         for (int j = 0; j < entry.data.length - 2; j += 3) {
            Vec3 curr = new Vec3(
               FiskMath.lerp(Mth.sin(i * f) * f1, entry.data[j], mult) * scale,
               FiskMath.lerp(Mth.cos(i * f) * f1, entry.data[j + 1], mult) * scale,
               entry.data[j + 2] * mult * scale
            );
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + j * 35160);
            }

            prev = curr;
            i++;
         }
      }
   }

   @Override
   public void render(JsonShape shape, Entity entity, float mult, float ticks, PoseStack pose, Vec3 color, float alpha) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);
         List<Vec3> strip = new ArrayList<>();

         for (int j = 0; j < entry.data.length - 2; j += 3) {
            strip.add(
               new Vec3(
                  FiskMath.lerp(Mth.sin(i * f) * f1, entry.data[j], mult),
                  FiskMath.lerp(Mth.cos(i * f) * f1, entry.data[j + 1], mult),
                  entry.data[j + 2] * mult
               )
            );
            i++;
         }

         BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);

         for (int k = 1; k < strip.size(); k++) {
            Vec3 p0 = strip.get(k - 1);
            Vec3 p1 = strip.get(k);
            buffer.addVertex(pose.last().pose(), (float)p0.x, (float)p0.y, (float)p0.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
            buffer.addVertex(pose.last().pose(), (float)p1.x, (float)p1.y, (float)p1.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
         }

         BufferUploader.drawWithShader(buffer.build());
      }
   }
}
