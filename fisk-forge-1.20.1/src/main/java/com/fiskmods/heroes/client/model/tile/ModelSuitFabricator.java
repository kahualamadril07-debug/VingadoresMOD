package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelSuitFabricator extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape12;
   public ModelRenderer shape13;
   public ModelRenderer shape14;
   public ModelRenderer shape15;
   public ModelRenderer shape16;
   public ModelRenderer shape17;
   public ModelRenderer shape18;
   public ModelRenderer shape19;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelSuitFabricator() {
      this.textureWidth = 128;
      this.textureHeight = 64;
      this.shape14 = new ModelRenderer(this, 36, 44);
      this.shape14.setRotationPoint(0.0F, -2.0F, 22.0F);
      this.shape14.addBox(-5.5F, -12.0F, 0.0F, 11, 12, 2, 0.0F);
      this.shape4 = new ModelRenderer(this, 0, 6);
      this.shape4.setRotationPoint(-4.0F, 0.0F, 0.0F);
      this.shape4.addBox(0.0F, 0.0F, 0.0F, 0, 10, 28, 0.0F);
      this.setRotateAngle(this.shape4, 0.0F, 0.0F, 0.5857325F);
      this.shape3 = new ModelRenderer(this, -10, 0);
      this.shape3.setRotationPoint(-4.5F, 0.0F, 0.0F);
      this.shape3.addBox(-4.0F, 0.0F, 0.0F, 4, 0, 28, 0.0F);
      this.setRotateAngle(this.shape3, 0.0F, 0.0F, -0.5857325F);
      this.shape13 = new ModelRenderer(this, 26, 44);
      this.shape13.mirror = true;
      this.shape13.setRotationPoint(4.0F, 0.0F, 0.0F);
      this.shape13.addBox(-3.0F, 0.0F, -0.01F, 3, 10, 2, 0.0F);
      this.setRotateAngle(this.shape13, 0.0F, 0.0F, -0.7330383F);
      this.shape9 = new ModelRenderer(this, 0, 44);
      this.shape9.setRotationPoint(0.0F, -2.0F, -8.0F);
      this.shape9.addBox(-5.5F, -12.0F, 0.0F, 11, 12, 2, 0.0F);
      this.shape16 = new ModelRenderer(this, 62, 44);
      this.shape16.setRotationPoint(-4.0F, 0.0F, 0.0F);
      this.shape16.addBox(0.0F, 0.0F, 0.01F, 3, 10, 2, 0.0F);
      this.setRotateAngle(this.shape16, 0.0F, 0.0F, 0.7330383F);
      this.shape10 = new ModelRenderer(this, 0, 28);
      this.shape10.setRotationPoint(-5.5F, -12.0F, 0.02F);
      this.shape10.addBox(-4.0F, 0.0F, 0.0F, 4, 2, 2, 0.0F);
      this.setRotateAngle(this.shape10, 0.0F, 0.0F, -0.7330383F);
      this.shape2 = new ModelRenderer(this, -28, 0);
      this.shape2.setRotationPoint(0.0F, -13.38F, -6.0F);
      this.shape2.addBox(-4.5F, 0.0F, 0.0F, 9, 0, 28, 0.0F);
      this.shape15 = new ModelRenderer(this, 12, 28);
      this.shape15.setRotationPoint(-5.5F, -12.0F, -0.02F);
      this.shape15.addBox(-4.0F, 0.0F, 0.0F, 4, 2, 2, 0.0F);
      this.setRotateAngle(this.shape15, 0.0F, 0.0F, -0.7330383F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 24.0F, 0.0F);
      this.shape1.addBox(-8.5F, -2.0F, -8.0F, 17, 2, 32, 0.0F);
      this.shape17 = new ModelRenderer(this, 12, 28);
      this.shape17.mirror = true;
      this.shape17.setRotationPoint(5.5F, -12.0F, -0.02F);
      this.shape17.addBox(0.0F, 0.0F, 0.0F, 4, 2, 2, 0.0F);
      this.setRotateAngle(this.shape17, 0.0F, 0.0F, 0.7330383F);
      this.shape5 = new ModelRenderer(this, 56, 6);
      this.shape5.setRotationPoint(-3.0F, 0.0F, 0.0F);
      this.shape5.addBox(0.0F, 0.0F, 0.0F, 0, 10, 28, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, 0.0F, 0.5857325F);
      this.shape19 = new ModelRenderer(this, 38, 0);
      this.shape19.setRotationPoint(0.0F, -4.7F, 0.0F);
      this.shape19.addBox(-7.0F, 0.0F, -6.0F, 14, 0, 28, 0.0F);
      this.shape7 = new ModelRenderer(this, 0, 6);
      this.shape7.mirror = true;
      this.shape7.setRotationPoint(4.0F, 0.0F, 0.0F);
      this.shape7.addBox(0.0F, 0.0F, 0.0F, 0, 10, 28, 0.0F);
      this.setRotateAngle(this.shape7, 0.0F, 0.0F, -0.5857325F);
      this.shape6 = new ModelRenderer(this, -10, 0);
      this.shape6.mirror = true;
      this.shape6.setRotationPoint(4.5F, 0.0F, 0.0F);
      this.shape6.addBox(0.0F, 0.0F, 0.0F, 4, 0, 28, 0.0F);
      this.setRotateAngle(this.shape6, 0.0F, 0.0F, 0.5857325F);
      this.shape12 = new ModelRenderer(this, 0, 28);
      this.shape12.mirror = true;
      this.shape12.setRotationPoint(5.5F, -12.0F, 0.02F);
      this.shape12.addBox(0.0F, 0.0F, 0.0F, 4, 2, 2, 0.0F);
      this.setRotateAngle(this.shape12, 0.0F, 0.0F, 0.7330383F);
      this.shape8 = new ModelRenderer(this, 56, 6);
      this.shape8.mirror = true;
      this.shape8.setRotationPoint(3.0F, 0.0F, 0.0F);
      this.shape8.addBox(0.0F, 0.0F, 0.0F, 0, 10, 28, 0.0F);
      this.setRotateAngle(this.shape8, 0.0F, 0.0F, -0.5857325F);
      this.shape18 = new ModelRenderer(this, 62, 44);
      this.shape18.mirror = true;
      this.shape18.setRotationPoint(4.0F, 0.0F, 0.0F);
      this.shape18.addBox(-3.0F, 0.0F, 0.01F, 3, 10, 2, 0.0F);
      this.setRotateAngle(this.shape18, 0.0F, 0.0F, -0.7330383F);
      this.shape11 = new ModelRenderer(this, 26, 44);
      this.shape11.setRotationPoint(-4.0F, 0.0F, 0.0F);
      this.shape11.addBox(0.0F, 0.0F, -0.01F, 3, 10, 2, 0.0F);
      this.setRotateAngle(this.shape11, 0.0F, 0.0F, 0.7330383F);
      this.shape1.addChild(this.shape14);
      this.shape3.addChild(this.shape4);
      this.shape2.addChild(this.shape3);
      this.shape12.addChild(this.shape13);
      this.shape1.addChild(this.shape9);
      this.shape15.addChild(this.shape16);
      this.shape9.addChild(this.shape10);
      this.shape1.addChild(this.shape2);
      this.shape14.addChild(this.shape15);
      this.shape14.addChild(this.shape17);
      this.shape3.addChild(this.shape5);
      this.shape1.addChild(this.shape19);
      this.shape6.addChild(this.shape7);
      this.shape2.addChild(this.shape6);
      this.shape9.addChild(this.shape12);
      this.shape6.addChild(this.shape8);
      this.shape17.addChild(this.shape18);
      this.shape10.addChild(this.shape11);
   }

   public void render(float f5) {
      this.shape1.render(f5);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
