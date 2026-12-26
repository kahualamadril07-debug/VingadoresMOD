// Port fiel do original 1.7.10 (Fase 6a) - cubo de modelo tbl (geometria/UV literais).
package com.fiskmods.heroes.client.pack.json.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * NOTA (1.21.1): no 1.7 isto era o ModelBox (via func_78790_a, versoes 2-4 do
 * .tbl) e o Tbl5ModelBox+Tbl5TexturedQuad (versao 5) — a geometria e o
 * layout de UV sao os mesmos (o Tbl5ModelBox copiou o ModelBox com expand
 * por eixo), entao as tres classes viram esta, com a emissao do Tessellator
 * imediato virando VertexConsumer sobre o PoseStack. O flip() do mirror
 * vira a ordem reversa dos vertices do quad na emissao.
 */
public class TblModelCube {
   // campos posX1..posZ2 do ModelBox 1.7 (sem expandir — usados pelo Mocap)
   public final float posX1;
   public final float posY1;
   public final float posZ1;
   public final float posX2;
   public final float posY2;
   public final float posZ2;
   // 8 vertices expandidos na ordem do Tbl5ModelBox: v7, v, v1, v2, v3, v4, v5, v6
   private final float[][] vertices = new float[8][3];
   // 6 quads literais do Tbl5ModelBox (indices de vertices)
   private static final int[][] QUADS = {
      {5, 1, 2, 6}, // {v4, v, v1, v5}
      {0, 4, 7, 3}, // {v7, v3, v6, v2}
      {5, 4, 0, 1}, // {v4, v3, v7, v}
      {2, 3, 7, 6}, // {v1, v2, v6, v5}
      {1, 0, 3, 2}, // {v, v7, v2, v1}
      {4, 5, 6, 7}  // {v3, v4, v5, v6}
   };
   // UVs por quad/vertice (4 pares normalizados, atribuicao do Tbl5TexturedQuad)
   private final float[][] uvs = new float[6][8];
   private final boolean flipped;

   public TblModelCube(
      int texOffX, int texOffY,
      float posX, float posY, float posZ,
      float dimX, float dimY, float dimZ,
      float expandX, float expandY, float expandZ,
      boolean mirror, float texWidth, float texHeight
   ) {
      this.posX1 = posX;
      this.posY1 = posY;
      this.posZ1 = posZ;
      this.posX2 = posX + dimX;
      this.posY2 = posY + dimY;
      this.posZ2 = posZ + dimZ;
      float f = posX + dimX;
      float f1 = posY + dimY;
      float f2 = posZ + dimZ;
      posX -= expandX;
      posY -= expandY;
      posZ -= expandZ;
      f += expandX;
      f1 += expandY;
      f2 += expandZ;
      if (mirror) {
         float f7 = f;
         f = posX;
         posX = f7;
      }

      this.setVertex(0, posX, posY, posZ);
      this.setVertex(1, f, posY, posZ);
      this.setVertex(2, f, f1, posZ);
      this.setVertex(3, posX, f1, posZ);
      this.setVertex(4, posX, posY, f2);
      this.setVertex(5, f, posY, f2);
      this.setVertex(6, f, f1, f2);
      this.setVertex(7, posX, f1, f2);
      this.setUvRect(0, texOffX + dimZ + dimX, texOffY + dimZ, texOffX + dimZ + dimX + dimZ, texOffY + dimZ + dimY, texWidth, texHeight);
      this.setUvRect(1, texOffX, texOffY + dimZ, texOffX + dimZ, texOffY + dimZ + dimY, texWidth, texHeight);
      this.setUvRect(2, texOffX + dimZ, texOffY, texOffX + dimZ + dimX, texOffY + dimZ, texWidth, texHeight);
      this.setUvRect(3, texOffX + dimZ + dimX, texOffY + dimZ, texOffX + dimZ + dimX + dimX, texOffY, texWidth, texHeight);
      this.setUvRect(4, texOffX + dimZ, texOffY + dimZ, texOffX + dimZ + dimX, texOffY + dimZ + dimY, texWidth, texHeight);
      this.setUvRect(5, texOffX + dimZ + dimX + dimZ, texOffY + dimZ, texOffX + dimZ + dimX + dimZ + dimX, texOffY + dimZ + dimY, texWidth, texHeight);
      this.flipped = mirror;
   }

   private void setVertex(int i, float x, float y, float z) {
      this.vertices[i][0] = x;
      this.vertices[i][1] = y;
      this.vertices[i][2] = z;
   }

   // fiel: Tbl5TexturedQuad — vertices[0]=(maxU,minV), [1]=(minU,minV),
   // [2]=(minU,maxV), [3]=(maxU,maxV), com o inset literal 0/width
   private void setUvRect(int quad, float minU, float minV, float maxU, float maxV, float width, float height) {
      float f = 0.0F / width;
      float f1 = 0.0F / height;
      this.uvs[quad][0] = maxU / width - f;
      this.uvs[quad][1] = minV / height + f1;
      this.uvs[quad][2] = minU / width + f;
      this.uvs[quad][3] = minV / height + f1;
      this.uvs[quad][4] = minU / width + f;
      this.uvs[quad][5] = maxV / height - f1;
      this.uvs[quad][6] = maxU / width - f;
      this.uvs[quad][7] = maxV / height - f1;
   }

   // fiel: ModelBox.draw/Tbl5ModelBox.func_78245_a — quads com a normal externa cross(b-a, c-a)
   public void render(PoseStack.Pose pose, VertexConsumer consumer, float scale, int packedLight, int packedOverlay, int color) {
      for (int q = 0; q < 6; q++) {
         int[] idx = QUADS[q];
         float[] a = this.vertices[idx[this.flipped ? 3 : 0]];
         float[] b = this.vertices[idx[this.flipped ? 2 : 1]];
         float[] c = this.vertices[idx[this.flipped ? 1 : 2]];
         float ux = b[0] - a[0];
         float uy = b[1] - a[1];
         float uz = b[2] - a[2];
         float vx = c[0] - a[0];
         float vy = c[1] - a[1];
         float vz = c[2] - a[2];
         float nx = uy * vz - uz * vy;
         float ny = uz * vx - ux * vz;
         float nz = ux * vy - uy * vx;
         float len = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
         if (len == 0.0F) {
            nx = 0.0F;
            ny = 1.0F;
            nz = 0.0F;
         } else {
            nx /= len;
            ny /= len;
            nz /= len;
         }

         for (int i = 0; i < 4; i++) {
            int s = this.flipped ? 3 - i : i;
            float[] v = this.vertices[idx[s]];
            consumer.addVertex(pose.pose(), v[0] * scale, v[1] * scale, v[2] * scale)
               .setColor(color)
               .setUv(this.uvs[q][s * 2], this.uvs[q][s * 2 + 1])
               .setOverlay(packedOverlay)
               .setLight(packedLight)
               .setNormal(pose, nx, ny, nz);
         }
      }
   }
}
