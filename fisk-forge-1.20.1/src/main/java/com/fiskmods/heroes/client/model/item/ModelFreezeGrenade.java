package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelFreezeGrenade extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape6;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelFreezeGrenade() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.shape2 = new ModelRenderer(this, 0, 11);
      this.shape2.setRotationPoint(-1.5F, 0.0F, 0.0F);
      this.shape2.addBox(-0.8F, -5.5F, -1.0F, 1, 12, 2, 0.0F);
      this.shape9 = new ModelRenderer(this, 10, 15);
      this.shape9.setRotationPoint(0.0F, -2.7F, 0.0F);
      this.shape9.addBox(-1.0F, -1.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape5 = new ModelRenderer(this, 9, 0);
      this.shape5.setRotationPoint(-1.0F, 3.0F, 0.0F);
      this.shape5.addBox(0.0F, 0.0F, -1.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, 0.0F, (float) (-Math.PI / 4));
      this.shape4 = new ModelRenderer(this, 9, 0);
      this.shape4.setRotationPoint(-1.0F, -3.0F, 0.0F);
      this.shape4.addBox(0.0F, -1.0F, -1.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.shape4, 0.0F, 0.0F, (float) (Math.PI / 4));
      this.shape11 = new ModelRenderer(this, 0, 25);
      this.shape11.setRotationPoint(0.0F, -0.4F, 0.0F);
      this.shape11.addBox(0.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F);
      this.shape10 = new ModelRenderer(this, 6, 18);
      this.shape10.setRotationPoint(0.0F, -0.4F, 0.0F);
      this.shape10.addBox(-1.0F, 0.0F, -2.0F, 2, 3, 4, 0.0F);
      this.shape7 = new ModelRenderer(this, 12, 0);
      this.shape7.setRotationPoint(0.0F, -1.2F, 0.0F);
      this.shape7.addBox(-1.5F, -0.5F, -1.5F, 3, 1, 3, 0.0F);
      this.shape3 = new ModelRenderer(this, 6, 11);
      this.shape3.setRotationPoint(-0.5F, -0.5F, 0.0F);
      this.shape3.addBox(-1.0F, -3.0F, -0.5F, 1, 6, 1, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-1.5F, 0.0F, -1.5F, 3, 8, 3, 0.0F);
      this.shape8 = new ModelRenderer(this, 10, 9);
      this.shape8.setRotationPoint(0.0F, -2.0F, 0.0F);
      this.shape8.addBox(-1.5F, -3.0F, -1.5F, 3, 3, 3, 0.0F);
      this.shape6 = new ModelRenderer(this, 12, 4);
      this.shape6.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape6.addBox(-1.0F, -3.0F, -1.0F, 2, 3, 2, 0.0F);
      this.shape1.addChild(this.shape2);
      this.shape8.addChild(this.shape9);
      this.shape3.addChild(this.shape5);
      this.shape3.addChild(this.shape4);
      this.shape1.addChild(this.shape11);
      this.shape1.addChild(this.shape10);
      this.shape6.addChild(this.shape7);
      this.shape2.addChild(this.shape3);
      this.shape6.addChild(this.shape8);
      this.shape1.addChild(this.shape6);
   }

   public void render() {
      this.shape1.render(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
