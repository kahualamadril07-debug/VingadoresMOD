package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Port fiel de ModelSpike (1.7.10): espinho piramidal construido via
 * ShapeRenderer (base + 4 lados + ponta), textura 1x1 fiel.
 */
public class ModelSpike {
   private final ShapeRenderer shape;

   public ModelSpike(float width, float sharpness, float texScale) {
      float maxU = texScale;
      float maxV = texScale / width;
      float length = 1.0F - sharpness;
      float s = maxV * (length - sharpness);
      float w = width / 2.0F;
      this.shape = new ShapeRenderer(1, 1);
      this.shape.startBuildingQuads();
      this.shape.addVertex(w, 0.0F, w, maxU, maxU);
      this.shape.addVertex(-w, 0.0F, w, 0.0F, maxU);
      this.shape.addVertex(-w, 0.0F, -w, 0.0F, 0.0F);
      this.shape.addVertex(w, 0.0F, -w, maxU, 0.0F);
      this.shape.build();
      this.shape.addVertex(-w, 0.0F, -w, 0.0F, 0.0F);
      this.shape.addVertex(-w, length, -w, 0.0F, maxV * length);
      this.shape.addVertex(w, length, -w, maxU, maxV * length);
      this.shape.addVertex(w, 0.0F, -w, maxU, 0.0F);
      this.shape.build();
      this.shape.addVertex(w, length, w, maxU, maxV * length);
      this.shape.addVertex(-w, length, w, 0.0F, maxV * length);
      this.shape.addVertex(-w, 0.0F, w, 0.0F, 0.0F);
      this.shape.addVertex(w, 0.0F, w, maxU, 0.0F);
      this.shape.build();
      this.shape.addVertex(-w, length, w, maxU, maxV * length);
      this.shape.addVertex(-w, length, -w, 0.0F, maxV * length);
      this.shape.addVertex(-w, 0.0F, -w, 0.0F, 0.0F);
      this.shape.addVertex(-w, 0.0F, w, maxU, 0.0F);
      this.shape.build();
      this.shape.addVertex(w, 0.0F, -w, 0.0F, 0.0F);
      this.shape.addVertex(w, length, -w, 0.0F, maxV * length);
      this.shape.addVertex(w, length, w, maxU, maxV * length);
      this.shape.addVertex(w, 0.0F, w, maxU, 0.0F);
      this.shape.build();
      this.shape.startBuilding(4);
      this.shape.addVertex(-w, length, -w, 0.0F, s);
      this.shape.addVertex(0.0F, 1.0F, 0.0F, maxU / 2.0F, 1.0F);
      this.shape.addVertex(w, length, -w, maxU, s);
      this.shape.build();
      this.shape.addVertex(0.0F, 1.0F, 0.0F, maxU / 2.0F, 1.0F);
      this.shape.addVertex(-w, length, w, 0.0F, s);
      this.shape.addVertex(w, length, w, maxU, s);
      this.shape.build();
      this.shape.addVertex(0.0F, 1.0F, 0.0F, maxU / 2.0F, 1.0F);
      this.shape.addVertex(-w, length, -w, 0.0F, s);
      this.shape.addVertex(-w, length, w, maxU, s);
      this.shape.build();
      this.shape.addVertex(w, length, -w, 0.0F, s);
      this.shape.addVertex(0.0F, 1.0F, 0.0F, maxU / 2.0F, 1.0F);
      this.shape.addVertex(w, length, w, maxU, s);
      this.shape.build();
   }

   public void render(PoseStack pose, VertexConsumer consumer, float scale) {
      this.shape.render(pose, consumer, scale, 0.0F, 0.0F, 1.0F, 1.0F);
   }
}
