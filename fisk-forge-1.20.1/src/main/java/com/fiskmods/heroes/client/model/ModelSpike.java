package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.compat.ModelBase;

public class ModelSpike extends ModelBase {
   private ShapeRenderer shape;

   public ModelSpike(float width, float sharpness, float texScale) {
      float maxU = texScale;
      float maxV = texScale / width;
      float length = 1.0F - sharpness;
      float s = maxV * (length - sharpness);
      float w = width / 2.0F;
      this.textureWidth = 1;
      this.textureHeight = 1;
      this.shape = new ShapeRenderer(this);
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

   public void render(float scale) {
      this.shape.render(scale);
   }
}
