package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import javax.vecmath.Point2f;
import com.fiskmods.heroes.client.compat.Tessellator;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public enum ShapeFormatCircles implements IShapeFormat {
   INSTANCE;

   ShapeFormatCircles() {
   }

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, new float[2], f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Point2f, Long> func) {
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float sides = entry.data[0];
         float radius = entry.data[1];
         float spin = entry.spin == null ? Mth.sin(1 + i) : entry.spin;
         float a = (float)Math.toRadians(shape.maxAngle / sides) * mult;
         Vec3 vec3 = Vec3.createVectorHelper(0.0, Mth.sin((ticks + i) / 5.0F) / 30.0F * scale, radius * scale);
         vec3.rotateAroundX(entry.rotation[0]);
         vec3.rotateAroundY(entry.rotation[1] * mult + Mth.sin(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3.rotateAroundX(entry.rotation[2]);
         Vec3 prev = null;

         for (int j = 0; j <= sides; j++) {
            Vec3 curr = Vectors.copy(vec3);
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + j * 35160);
            }

            prev = curr;
            vec3.rotateAroundY(a);
         }

         i++;
      }
   }

   @Override
   public void render(JsonShape shape, Entity entity, float mult, float ticks) {
      Tessellator tessellator = Tessellator.instance;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float sides = entry.data[0];
         float size = entry.data[1];
         float spin = entry.spin == null ? Mth.sin(1 + i) : entry.spin;
         float a = (float)Math.toRadians(shape.maxAngle / sides) * mult;
         Vec3 vec3 = Vec3.createVectorHelper(0.0, Mth.sin((ticks + i) / 5.0F) / 30.0F, size);
         vec3.rotateAroundX(entry.rotation[0]);
         vec3.rotateAroundY(entry.rotation[1] * mult + Mth.sin(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3.rotateAroundX(entry.rotation[2]);
         tessellator.startDrawing(3);

         for (int j = 0; j <= sides; j++) {
            tessellator.addVertex(vec3.xCoord, vec3.yCoord, vec3.zCoord);
            vec3.rotateAroundY(a);
         }

         tessellator.draw();
         i++;
      }
   }
}
