package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Port fiel de ModelMiniPizza (1.7.10): quadrados da mini pizza do forno (32x16). */
public class ModelMiniPizza {
   private final ShapeRenderer shape;

   public ModelMiniPizza(int u, int v) {
      float w = 10.0F;
      float h0 = 5.0F;
      float h1 = h0 + 1.0F;
      this.shape = new ShapeRenderer(32, 16);
      this.shape.startBuildingQuads();
      this.shape.addVertex(-w / 2.0F, h1, w / 2.0F, u, v + w);
      this.shape.addVertex(w / 2.0F, h1, w / 2.0F, u + w, v + w);
      this.shape.addVertex(w / 2.0F, h1, -w / 2.0F, u + w, v);
      this.shape.addVertex(-w / 2.0F, h1, -w / 2.0F, u, v);
      this.shape.build();
      v = (int)(v + w);
      this.shape.startBuildingQuads();
      this.shape.addVertex(w / 2.0F, h0, w / 2.0F, u + w, v + 1);
      this.shape.addVertex(w / 2.0F, h1, w / 2.0F, u + w, v);
      this.shape.addVertex(-w / 2.0F, h1, w / 2.0F, u, v);
      this.shape.addVertex(-w / 2.0F, h0, w / 2.0F, u, v + 1);
      this.shape.build();
      this.shape.startBuildingQuads();
      this.shape.addVertex(-w / 2.0F, h1, -w / 2.0F, u + w, v);
      this.shape.addVertex(w / 2.0F, h1, -w / 2.0F, u, v);
      this.shape.addVertex(w / 2.0F, h0, -w / 2.0F, u, v + 1);
      this.shape.addVertex(-w / 2.0F, h0, -w / 2.0F, u + w, v + 1);
      this.shape.build();
      this.shape.startBuildingQuads();
      this.shape.addVertex(w / 2.0F, h1, -w / 2.0F, u + w, v);
      this.shape.addVertex(w / 2.0F, h1, w / 2.0F, u, v);
      this.shape.addVertex(w / 2.0F, h0, w / 2.0F, u, v + 1);
      this.shape.addVertex(-w / 2.0F, h0, -w / 2.0F, u, v + 1);
      this.shape.build();
      this.shape.startBuildingQuads();
      this.shape.addVertex(-w / 2.0F, h0, w / 2.0F, u + w, v + 1);
      this.shape.addVertex(-w / 2.0F, h1, w / 2.0F, u + w, v);
      this.shape.addVertex(-w / 2.0F, h1, -w / 2.0F, u, v);
      this.shape.addVertex(-w / 2.0F, h0, -w / 2.0F, u, v + 1);
      this.shape.build();
   }

   public void render(PoseStack poseStack, VertexConsumer consumer) {
      this.shape.render(poseStack, consumer, 0.0625F, 0.0F, 0.0F, 1.0F, 1.0F);
   }
}
