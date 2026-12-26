package com.fiskmods.heroes.client.model.shape;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;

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
      for (int i = 0; i < this.vertexPositions.length; i += 5) {
         consumer.addVertex(poseStack.last().pose(),
               this.vertexPositions[i] * scale,
               this.vertexPositions[i + 1] * scale,
               this.vertexPositions[i + 2] * scale)
            .setColor(1.0F, 1.0F, 1.0F, 1.0F)
            .setUv(this.vertexPositions[i + 3] * uvScaleU + uvOffU, this.vertexPositions[i + 4] * uvScaleV + uvOffV)
            .setOverlay(0)
            .setLight(15728880)
            .setNormal(poseStack.last().normal(), 0.0F, 1.0F, 0.0F);
      }
   }
}
