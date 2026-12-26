// Port fiel do original 1.7.10 (Fase 6k) - formato CIRCLES (poligonos circulares).
// NOTA (1.21.1): render() via Tessellator vira BufferBuilder LINES com pares
// de vertices por segmento (padrao SHRenderHooks); func_76126_a = Mth.sin.
package com.fiskmods.heroes.client.pack.json.shape;

import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.util.VecMath.Point2f;
import com.fiskmods.heroes.util.Vectors;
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
         Vec3 vec3 = new Vec3(0.0, Mth.sin((ticks + i) / 5.0F) / 30.0F * scale, radius * scale);
         vec3 = vec3.xRot(entry.rotation[0]);
         vec3 = vec3.yRot(entry.rotation[1] * mult + Mth.sin(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3 = vec3.xRot(entry.rotation[2]);
         Vec3 prev = null;

         for (int j = 0; j <= sides; j++) {
            Vec3 curr = Vectors.copy(vec3);
            if (j > 0) {
               func.accept(prev, curr, entry.size, entry.seed + j * 35160);
            }

            prev = curr;
            vec3 = vec3.yRot(a);
         }

         i++;
      }
   }

   @Override
   public void render(JsonShape shape, Entity entity, float mult, float ticks, PoseStack pose, Vec3 color, float alpha) {
      int i = 0;

      for (ShapeEntry entry : shape.shapes) {
         float sides = entry.data[0];
         float size = entry.data[1];
         float spin = entry.spin == null ? Mth.sin(1 + i) : entry.spin;
         float a = (float)Math.toRadians(shape.maxAngle / sides) * mult;
         Vec3 vec3 = new Vec3(0.0, Mth.sin((ticks + i) / 5.0F) / 30.0F, size);
         vec3 = vec3.xRot(entry.rotation[0]);
         vec3 = vec3.yRot(entry.rotation[1] * mult + Mth.sin(1 + i) * 3.14F * (1.0F - mult) - spin * ticks / 20.0F);
         vec3 = vec3.xRot(entry.rotation[2]);
         List<Vec3> strip = new ArrayList<>();

         for (int j = 0; j <= sides; j++) {
            strip.add(vec3);
            vec3 = vec3.yRot(a);
         }

         this.drawStrip(pose, color, alpha, strip);
         i++;
      }
   }

   private void drawStrip(PoseStack pose, Vec3 color, float alpha, List<Vec3> strip) {
      BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.LINES, DefaultVertexFormat.POSITION_COLOR);

      for (int i = 1; i < strip.size(); i++) {
         Vec3 p0 = strip.get(i - 1);
         Vec3 p1 = strip.get(i);
         buffer.addVertex(pose.last().pose(), (float)p0.x, (float)p0.y, (float)p0.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
         buffer.addVertex(pose.last().pose(), (float)p1.x, (float)p1.y, (float)p1.z).setColor((float)color.x, (float)color.y, (float)color.z, alpha);
      }

      BufferUploader.drawWithShader(buffer.build());
   }
}
