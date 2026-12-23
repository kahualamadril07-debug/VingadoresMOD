package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.compat.ModelBase;

public class ModelMiniPizza extends ModelBase {
   private ShapeRenderer shape;

   public ModelMiniPizza(int u, int v) {
      float w = 10.0F;
      float h0 = 5.0F;
      float h1 = h0 + 1.0F;
      this.textureWidth = 32;
      this.textureHeight = 16;
      this.shape = new ShapeRenderer(this);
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
      this.shape.addVertex(w / 2.0F, h0, -w / 2.0F, u + w, v + 1);
      this.shape.build();
      this.shape.startBuildingQuads();
      this.shape.addVertex(-w / 2.0F, h0, w / 2.0F, u + w, v + 1);
      this.shape.addVertex(-w / 2.0F, h1, w / 2.0F, u + w, v);
      this.shape.addVertex(-w / 2.0F, h1, -w / 2.0F, u, v);
      this.shape.addVertex(-w / 2.0F, h0, -w / 2.0F, u, v + 1);
      this.shape.build();
   }

   public void render(float scale) {
      this.shape.render(scale);
   }
}
