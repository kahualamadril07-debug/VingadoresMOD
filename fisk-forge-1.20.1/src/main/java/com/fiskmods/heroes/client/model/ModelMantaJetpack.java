package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelMantaJetpack extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape12;
   public ModelRenderer shape13;
   public ModelRenderer shape14;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelMantaJetpack() {
      this.textureWidth = 32;
      this.textureHeight = 16;
      this.shape8 = new ModelRenderer(this, 8, 3);
      this.shape8.setRotationPoint(0.0F, 0.0F, 2.0F);
      this.shape8.addBox(-1.49F, 0.0F, -1.0F, 3, 2, 1, 0.0F);
      this.setRotateAngle(this.shape8, (float) (-Math.PI / 6), 0.0F, 0.0F);
      this.shape5 = new ModelRenderer(this, 6, 8);
      this.shape5.setRotationPoint(0.0F, 2.0F, 0.0F);
      this.shape5.addBox(-1.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape5, (float) (-Math.PI / 6), 0.0F, 0.0F);
      this.shape9 = new ModelRenderer(this, 16, 0);
      this.shape9.setRotationPoint(-2.2F, -1.0F, 1.6F);
      this.shape9.addBox(-3.0F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
      this.setRotateAngle(this.shape9, (float) (Math.PI / 18), (float) (Math.PI / 10), (float) (Math.PI / 18));
      this.shape6 = new ModelRenderer(this, 6, 11);
      this.shape6.setRotationPoint(0.0F, 2.0F, -1.0F);
      this.shape6.addBox(-1.0F, 0.0F, 0.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape6, 0.38397244F, 0.0F, 0.0F);
      this.shape7 = new ModelRenderer(this, 8, 0);
      this.shape7.setRotationPoint(0.0F, -1.7F, 2.1F);
      this.shape7.addBox(-1.49F, -2.0F, -1.0F, 3, 2, 1, 0.0F);
      this.setRotateAngle(this.shape7, 0.5061455F, 0.0F, 0.0F);
      this.shape13 = new ModelRenderer(this, 12, 8);
      this.shape13.mirror = true;
      this.shape13.setRotationPoint(1.5F, 1.3F, 0.0F);
      this.shape13.addBox(-1.0F, 0.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape11 = new ModelRenderer(this, 18, 6);
      this.shape11.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape11.addBox(-0.5F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape11, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape3 = new ModelRenderer(this, 0, 11);
      this.shape3.setRotationPoint(0.0F, -1.6F, 2.6F);
      this.shape3.addBox(-1.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape3, -0.10471976F, 0.0F, 0.0F);
      this.shape12 = new ModelRenderer(this, 16, 0);
      this.shape12.mirror = true;
      this.shape12.setRotationPoint(2.2F, -1.0F, 1.6F);
      this.shape12.addBox(0.0F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
      this.setRotateAngle(this.shape12, (float) (Math.PI / 18), (float) (-Math.PI / 10), (float) (-Math.PI / 18));
      this.shape4 = new ModelRenderer(this, 0, 8);
      this.shape4.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape4.addBox(-1.0F, -2.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape4, 0.6632251F, 0.0F, 0.0F);
      this.shape2 = new ModelRenderer(this, 8, 6);
      this.shape2.setRotationPoint(0.0F, 4.0F, 1.0F);
      this.shape2.addBox(-1.5F, 0.0F, -1.0F, 3, 1, 1, 0.0F);
      this.setRotateAngle(this.shape2, (float) (-Math.PI / 4), 0.0F, 0.0F);
      this.shape10 = new ModelRenderer(this, 12, 8);
      this.shape10.setRotationPoint(-1.5F, 1.3F, 0.0F);
      this.shape10.addBox(-1.0F, 0.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape14 = new ModelRenderer(this, 18, 6);
      this.shape14.mirror = true;
      this.shape14.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape14.addBox(-1.5F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape14, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 3.3F, 1.9F);
      this.shape1.addBox(-1.5F, -3.0F, 0.0F, 3, 7, 1, 0.0F);
      this.shape1.addChild(this.shape8);
      this.shape3.addChild(this.shape5);
      this.shape1.addChild(this.shape9);
      this.shape5.addChild(this.shape6);
      this.shape1.addChild(this.shape7);
      this.shape12.addChild(this.shape13);
      this.shape9.addChild(this.shape11);
      this.shape1.addChild(this.shape3);
      this.shape1.addChild(this.shape12);
      this.shape3.addChild(this.shape4);
      this.shape1.addChild(this.shape2);
      this.shape9.addChild(this.shape10);
      this.shape12.addChild(this.shape14);
   }

   public void render(float scale) {
      this.shape1.render(scale);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
