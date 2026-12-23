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

public enum ShapeFormatLines implements IShapeFormat {
   INSTANCE;

   ShapeFormatLines() {
   }

   @Override
   public float[] read(JsonReader in) throws IOException {
      return JsonHelper.readArray(in, f -> f);
   }

   @Override
   public void renderLines(JsonShape shape, Entity entity, float scale, float mult, float ticks, QuadConsumer<Vec3, Vec3, Point2f, Long> func) {
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float f = (float)(entry.data.length * 360 / Math.PI);
         Vec3 prev = null;

         for (int j = 0; j < entry.data.length - 2; j += 3) {
            Vec3 curr = Vec3.func_72443_a(
               FiskMath.lerp(MathHelper.func_76126_a(i * f) * f1, entry.data[j], mult) * scale,
               FiskMath.lerp(MathHelper.func_76134_b(i * f) * f1, entry.data[j + 1], mult) * scale,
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
   public void render(JsonShape shape, Entity entity, float mult, float ticks) {
      Tessellator tessellator = Tessellator.field_78398_a;
      float f1 = mult / 2.0F;
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         tessellator.func_78371_b(3);
         float f = (float)(entry.data.length * 360 / Math.PI);

         for (int j = 0; j < entry.data.length - 2; j += 3) {
            tessellator.func_78377_a(
               FiskMath.lerp(MathHelper.func_76126_a(i * f) * f1, entry.data[j], mult),
               FiskMath.lerp(MathHelper.func_76134_b(i * f) * f1, entry.data[j + 1], mult),
               entry.data[j + 2] * mult
            );
            i++;
         }

         tessellator.func_78381_a();
      }
   }
}
