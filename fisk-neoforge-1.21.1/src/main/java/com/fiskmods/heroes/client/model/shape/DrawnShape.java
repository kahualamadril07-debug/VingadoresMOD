package com.fiskmods.heroes.client.model.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;

/**
 * Port fiel de DrawnShape (1.7.10): lote de vértices (pos+uv) de um ShapeRenderer.
 * NOTA (1.21.1): o draw via Tessellator vira emissão no VertexConsumer corrente
 * (o chamador abre o buffer no modo dos vértices, QUADS nos usos atuais); a
 * transformação de UV (matriz de textura do GL) entra como offset/escala aqui.
 */
public class DrawnShape {
   // vértices achatados: quádruplas (x, y, z, u, v) por vértice
   public float[] vertexPositions;
   public int vertexMode;

   public DrawnShape(int mode, float[]... vertices) {
      this.vertexMode = mode;
      this.vertexPositions = new float[vertices.length * 5];
      for (int i = 0; i < vertices.length; i++) {
         System.arraycopy(vertices[i], 0, this.vertexPositions, i * 5, 5);
      }
   }

   public DrawnShape(int mode, float u, float v, Vec3... vectors) {
      this.vertexMode = mode;
      this.vertexPositions = new float[vectors.length * 5];

      for (int i = 0; i < vectors.length; i++) {
         this.vertexPositions[i * 5] = (float)vectors[i].x;
         this.vertexPositions[i * 5 + 1] = (float)vectors[i].y;
         this.vertexPositions[i * 5 + 2] = (float)vectors[i].z;
         this.vertexPositions[i * 5 + 3] = u;
         this.vertexPositions[i * 5 + 4] = v;
      }
   }

   public DrawnShape(int mode, Vec3... vectors) {
      this(mode, 0.0F, 0.0F, vectors);
   }

   public void draw(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      this.draw(poseStack, consumer, scale, new Matrix3f(new org.joml.Matrix4f().translate(uvOffU, uvOffV, 0.0F).scale(uvScaleU, uvScaleV, 1.0F)), 1.0F, 1.0F, 1.0F, 1.0F);
   }

   // fiel: matriz de textura do GL 1.7 (escala/rotacao/translacao de UV) + cor do setGlColor
   public void draw(PoseStack poseStack, VertexConsumer consumer, float scale, Matrix3f uvMatrix, float r, float g, float b, float a) {
      for (int i = 0; i < this.vertexPositions.length; i += 5) {
         float u = this.vertexPositions[i + 3];
         float v = this.vertexPositions[i + 4];
         float uu = uvMatrix.m00 * u + uvMatrix.m01 * v + uvMatrix.m02;
         float vv = uvMatrix.m10 * u + uvMatrix.m11 * v + uvMatrix.m12;
         consumer.addVertex(poseStack.last().pose(),
               this.vertexPositions[i] * scale,
               this.vertexPositions[i + 1] * scale,
               this.vertexPositions[i + 2] * scale)
            .setColor(r, g, b, a)
            .setUv(uu, vv)
            .setOverlay(0)
            .setLight(15728880)
            .setNormal(poseStack.last(), 0.0F, 1.0F, 0.0F);
      }
   }
}
