package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelBulletPress extends ModelBase {
   private final ModelRenderer bench;
   private final ModelRenderer block;
   private final ModelRenderer top;
   private final ModelRenderer topScrews;

   public ModelBulletPress() {
      this.textureWidth = 128;
      this.textureHeight = 128;
      this.block = new ModelRenderer(this);
      this.block.setRotationPoint(0.0F, 24.0F, 0.0F);
      this.block.cubeList.add(new ModelBox(this.block, 36, 58, -6.5F, -19.0F, 3.5F, 4, 7, 4, 0.0F));
      this.block.cubeList.add(new ModelBox(this.block, 0, 0, 2.5F, -19.0F, 3.5F, 4, 7, 4, 0.0F));
      this.block.cubeList.add(new ModelBox(this.block, 0, 0, -8.0F, -12.0F, -8.0F, 16, 12, 16, 0.0F));
      this.top = new ModelRenderer(this);
      this.top.setRotationPoint(0.0F, 3.0F, 0.0F);
      this.block.addChild(this.top);
      this.top.cubeList.add(new ModelBox(this.top, 52, 62, 2.5F, -30.0F, 3.5F, 4, 2, 4, 0.0F));
      this.top.cubeList.add(new ModelBox(this.top, 18, 61, -6.5F, -30.0F, 3.5F, 4, 2, 4, 0.0F));
      this.top.cubeList.add(new ModelBox(this.top, 0, 28, -7.0F, -35.0F, -7.0F, 14, 5, 15, 0.0F));
      this.top.cubeList.add(new ModelBox(this.top, 28, 49, -5.0F, -29.0F, -5.5F, 10, 2, 7, 0.0F));
      this.top.cubeList.add(new ModelBox(this.top, 48, 0, -6.5F, -30.0F, -6.0F, 13, 1, 8, 0.0F));
      this.top.cubeList.add(new ModelBox(this.block, 43, 33, -6.0F, -28.0F, 4.0F, 3, 6, 3, 0.0F));
      this.top.cubeList.add(new ModelBox(this.block, 0, 28, 3.0F, -28.0F, 4.0F, 3, 6, 3, 0.0F));
      this.topScrews = new ModelRenderer(this);
      this.topScrews.setRotationPoint(0.0F, -17.0F, -2.0F);
      this.top.addChild(this.topScrews);
      this.setRotationAngle(this.topScrews, 0.0F, 1.5708F, 0.0F);
      this.topScrews.cubeList.add(new ModelBox(this.topScrews, 8, 11, -3.75F, -12.75F, 5.25F, 1, 1, 1, 0.0F));
      this.topScrews.cubeList.add(new ModelBox(this.topScrews, 12, 0, 2.75F, -12.75F, 5.25F, 1, 1, 1, 0.0F));
      this.topScrews.cubeList.add(new ModelBox(this.topScrews, 12, 2, 2.75F, -12.75F, -6.25F, 1, 1, 1, 0.0F));
      this.topScrews.cubeList.add(new ModelBox(this.topScrews, 11, 12, -3.75F, -12.75F, -6.25F, 1, 1, 1, 0.0F));
      this.bench = new ModelRenderer(this);
      this.bench.setRotationPoint(0.0F, 0.0F, -2.0F);
      this.block.addChild(this.bench);
      this.setRotationAngle(this.bench, 0.0F, -1.5708F, 0.0F);
      this.bench.cubeList.add(new ModelBox(this.bench, 4, 11, 2.75F, -13.25F, -7.25F, 1, 1, 1, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 0, 11, 2.75F, -13.25F, 6.25F, 1, 1, 1, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 0, 2, -3.75F, -13.25F, 6.25F, 1, 1, 1, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 0, 0, -3.75F, -13.25F, -7.25F, 1, 1, 1, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 0, 61, -3.5F, -17.0F, 3.75F, 7, 4, 2, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 48, 9, -3.5F, -17.0F, -5.75F, 7, 4, 2, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 57, 53, -3.5F, -17.0F, -2.5F, 7, 4, 5, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 0, 48, -4.0F, -18.0F, -6.0F, 8, 1, 12, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 43, 33, -4.0F, -13.0F, -7.5F, 8, 1, 15, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 43, 28, -2.5F, -20.0F, -1.5F, 5, 2, 3, 0.0F));
      this.bench.cubeList.add(new ModelBox(this.bench, 58, 22, -1.0F, -19.0F, -3.0F, 2, 2, 6, 0.0F));
   }

   public void render(float t, float scale) {
      this.top.rotationPointY = 3.0F + t * 4.5F;
      this.block.render(scale);
   }

   public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
