package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.client.compat.ModelBase;
import net.minecraft.world.phys.Vec3;

public class ModelSphere extends ModelBase {
   private ShapeRenderer shape = new ShapeRenderer(this);

   public ModelSphere(float radius, int equatorSegs, int domeSegs) {
      this.shape.startBuildingQuads();
      Vec3[][] verts = new Vec3[equatorSegs][domeSegs];

      for (int i = 0; i < equatorSegs; i++) {
         float f = (float)i / equatorSegs;

         for (int j = 0; j < domeSegs; j++) {
            Vec3 v = Vec3.createVectorHelper(0.0, radius, 0.0);
            v.rotateAroundX((float)Math.toRadians((float)j / domeSegs * 180.0F));
            v.rotateAroundY((float)Math.toRadians(f * 360.0F));
            verts[i][j] = v;
         }
      }

      Vec3 v0 = Vec3.createVectorHelper(0.0, -radius, 0.0);

      for (int i = 0; i < equatorSegs; i++) {
         float f0 = (float)i / equatorSegs;
         float f1 = (float)(i + 1) / equatorSegs;

         for (int j = domeSegs - 2; j >= 0; j--) {
            float f10 = (float)j / domeSegs;
            float f11 = (float)(j + 1) / domeSegs;
            this.shape.addVertex(verts[(i + 1) % equatorSegs][(j + 1) % domeSegs], this.textureWidth * f1, this.textureHeight * f11);
            this.shape.addVertex(verts[(i + 1) % equatorSegs][j % domeSegs], this.textureWidth * f1, this.textureHeight * f10);
            this.shape.addVertex(verts[i % equatorSegs][j % domeSegs], this.textureWidth * f0, this.textureHeight * f10);
            this.shape.addVertex(verts[i % equatorSegs][(j + 1) % domeSegs], this.textureWidth * f0, this.textureHeight * f11);
         }

         float f10 = (float)(domeSegs - 1) / domeSegs;
         Vec3 v00 = verts[i % equatorSegs][domeSegs - 1];
         Vec3 v01 = verts[(i + 1) % equatorSegs][domeSegs - 1];
         this.shape.addVertex(v00, this.textureWidth * f0, this.textureHeight * f10);
         this.shape.addVertex(v0, this.textureWidth * f0, this.textureHeight);
         this.shape.addVertex(v0, this.textureWidth * f1, this.textureHeight);
         this.shape.addVertex(v01, this.textureWidth * f1, this.textureHeight * f10);
      }

      this.shape.build();
   }

   public void render(float scale) {
      this.shape.render(scale);
   }
}
