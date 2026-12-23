package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.Vectors;
import com.fiskmods.heroes.util.function.QuadConsumer;
import com.google.gson.stream.JsonReader;
import java.io.IOException;
import javax.vecmath.Point2f;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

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
         float spin = entry.spin == null ? MathHelper.func_76126_a(1 + i) : entry.spin;
         float a = (float)Math.toRadians(shape.maxAngle / sides) * mult;
         Vec3 vec3 = Vec3.func_72443_a(0.0, MathHelper.func_76126_a((ticks + i) / 5.0F) / 30.0F * scale, radius * scale);
         vec3.func_72440_a(entry.rotation[0]);
         vec3.func_72442_b(entry.rotation[1] * mult + MathHelper.func_76126_a(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3.func_72440_a(entry.rotation[2]);
         Vec3 prev = null;

         for (int j = 0; j <= sides; j++) {
            Vec3 curr = Vectors.copy(vec3);
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + j * 35160);
            }

            prev = curr;
            vec3.func_72442_b(a);
         }

         i++;
      }
   }

   @Override
   public void render(JsonShape shape, Entity entity, float mult, float ticks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float sides = entry.data[0];
         float size = entry.data[1];
         float spin = entry.spin == null ? MathHelper.func_76126_a(1 + i) : entry.spin;
         float a = (float)Math.toRadians(shape.maxAngle / sides) * mult;
         Vec3 vec3 = Vec3.func_72443_a(0.0, MathHelper.func_76126_a((ticks + i) / 5.0F) / 30.0F, size);
         vec3.func_72440_a(entry.rotation[0]);
         vec3.func_72442_b(entry.rotation[1] * mult + MathHelper.func_76126_a(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3.func_72440_a(entry.rotation[2]);
         tessellator.func_78371_b(3);

         for (int j = 0; j <= sides; j++) {
            tessellator.func_78377_a(vec3.field_72450_a, vec3.field_72448_b, vec3.field_72449_c);
            vec3.func_72442_b(a);
         }

         tessellator.func_78381_a();
         i++;
      }
   }
}
