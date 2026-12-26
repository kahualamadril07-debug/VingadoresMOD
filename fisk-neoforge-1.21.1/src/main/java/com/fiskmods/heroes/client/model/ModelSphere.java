package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;

/**
 * Port fiel de ModelSphere (1.7.10): esfera procedural de quads com UV por fração.
 * NOTA (1.21.1): o ctor(ModelBase) do original lia o tamanho de textura padrão
 * do ModelBase (64x64) — mantido literal aqui.
 */
public class ModelSphere {
   private final ShapeRenderer shape;

   public ModelSphere(float radius, int equatorSegs, int domeSegs) {
      this.shape = new ShapeRenderer(64, 64);
      this.shape.startBuildingQuads();
      Vec3[][] verts = new Vec3[equatorSegs][domeSegs];

      for (int i = 0; i < equatorSegs; i++) {
         float f = (float)i / equatorSegs;

         for (int j = 0; j < domeSegs; j++) {
            Vec3 v = new Vec3(0.0, radius, 0.0);
            v = rotateAroundX(v, Math.toRadians((float)j / domeSegs * 180.0F));
            v = rotateAroundY(v, Math.toRadians(f * 360.0F));
            verts[i][j] = v;
         }
      }

      Vec3 v0 = new Vec3(0.0, -radius, 0.0);

      for (int i = 0; i < equatorSegs; i++) {
         float f0 = (float)i / equatorSegs;
         float f1 = (float)(i + 1) / equatorSegs;

         for (int j = domeSegs - 2; j >= 0; j--) {
            float f10 = (float)j / domeSegs;
            float f11 = (float)(j + 1) / domeSegs;
            this.shape.addVertex(verts[(i + 1) % equatorSegs][(j + 1) % domeSegs], this.shape.textureWidth * f1, this.shape.textureHeight * f11);
            this.shape.addVertex(verts[(i + 1) % equatorSegs][j % domeSegs], this.shape.textureWidth * f1, this.shape.textureHeight * f10);
            this.shape.addVertex(verts[i % equatorSegs][j % domeSegs], this.shape.textureWidth * f0, this.shape.textureHeight * f10);
            this.shape.addVertex(verts[i % equatorSegs][(j + 1) % domeSegs], this.shape.textureWidth * f0, this.shape.textureHeight * f11);
         }

         float f10 = (float)(domeSegs - 1) / domeSegs;
         Vec3 v00 = verts[i % equatorSegs][domeSegs - 1];
         Vec3 v01 = verts[(i + 1) % equatorSegs][domeSegs - 1];
         this.shape.addVertex(v00, this.shape.textureWidth * f0, this.shape.textureHeight * f10);
         this.shape.addVertex(v01, this.shape.textureWidth * f1, this.shape.textureHeight * f10);
         this.shape.addVertex(v0, this.shape.textureWidth * f1, this.shape.textureHeight);
         this.shape.addVertex(v0, this.shape.textureWidth * f0, this.shape.textureHeight);
      }

      this.shape.build();
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, float scale, float uvOffU, float uvOffV, float uvScaleU, float uvScaleV) {
      this.shape.render(poseStack, consumer, scale, uvOffU, uvOffV, uvScaleU, uvScaleV);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, float scale, Matrix3f uvMatrix, float r, float g, float b, float a) {
      this.shape.render(poseStack, consumer, scale, uvMatrix, r, g, b, a);
   }

   // fiéis: rotações do Vec3 1.7.10 (fórmulas literais)
   private static Vec3 rotateAroundX(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.y * d1 + v.z * d2;
      double d4 = v.z * d1 - v.y * d2;
      return new Vec3(v.x, d4, d3);
   }

   private static Vec3 rotateAroundY(Vec3 v, double angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      double d3 = v.x * d1 + v.z * d2;
      double d4 = v.z * d1 - v.x * d2;
      return new Vec3(d4, v.y, d3);
   }
}
