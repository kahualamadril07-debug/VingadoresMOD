package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelGrapplingGun extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape12;
   public ModelRenderer shape13;
   public ModelRenderer shape14;
   public ModelRenderer shape15;

   public ModelGrapplingGun() {
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.shape2 = new ModelRenderer(this, 0, 12);
      this.shape2.setRotationPoint(0.0F, 5.0F, 0.4F);
      this.shape2.addBox(-1.0F, -2.0F, -1.0F, 2, 2, 1, 0.0F);
      this.shape5 = new ModelRenderer(this, 7, 6);
      this.shape5.setRotationPoint(0.0F, -0.5F, -0.3F);
      this.shape5.addBox(-0.5F, 0.0F, 0.0F, 1, 2, 1, 0.0F);
      this.setRotateAngle(this.shape5, -0.33161256F, 0.0F, 0.0F);
      this.shape14 = new ModelRenderer(this, 10, 0);
      this.shape14.mirror = true;
      this.shape14.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape14.addBox(-0.8F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.shape9 = new ModelRenderer(this, 5, 17);
      this.shape9.setRotationPoint(0.0F, 0.0F, -2.0F);
      this.shape9.addBox(-1.0F, -2.0F, -7.0F, 2, 2, 7, 0.0F);
      this.setRotateAngle(this.shape9, -0.33161256F, 0.0F, 0.0F);
      this.shape4 = new ModelRenderer(this, 6, 0);
      this.shape4.setRotationPoint(0.0F, 0.0F, -1.0F);
      this.shape4.addBox(-1.0F, -1.0F, -1.0F, 2, 1, 1, 0.0F);
      this.setRotateAngle(this.shape4, (float) (-Math.PI / 9), 0.0F, 0.0F);
      this.shape7 = new ModelRenderer(this, 6, 4);
      this.shape7.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape7.addBox(-1.5F, -3.0F, -3.9F, 3, 3, 5, 0.0F);
      this.setRotateAngle(this.shape7, (float) (-Math.PI * 2.0 / 9.0), 0.0F, 0.0F);
      this.shape8 = new ModelRenderer(this, 0, 21);
      this.shape8.setRotationPoint(0.0F, 0.0F, 0.5F);
      this.shape8.addBox(-1.0F, -1.0F, -2.0F, 2, 1, 2, 0.0F);
      this.setRotateAngle(this.shape8, 0.33161256F, 0.0F, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-1.0F, 0.0F, 0.0F, 2, 5, 2, 0.0F);
      this.setRotateAngle(this.shape1, (float) (Math.PI * 2.0 / 9.0), 0.0F, 0.0F);
      this.shape3 = new ModelRenderer(this, 17, 6);
      this.shape3.setRotationPoint(0.0F, -2.0F, -1.0F);
      this.shape3.addBox(-1.0F, -2.0F, 0.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape3, -0.33161256F, 0.0F, 0.0F);
      this.shape11 = new ModelRenderer(this, 14, 12);
      this.shape11.setRotationPoint(0.0F, -3.7F, 0.7F);
      this.shape11.addBox(-1.0F, 0.0F, -2.0F, 2, 3, 2, 0.0F);
      this.setRotateAngle(this.shape11, 0.715585F, 0.0F, 0.0F);
      this.shape13 = new ModelRenderer(this, 10, 0);
      this.shape13.setRotationPoint(0.0F, 0.3F, -1.3F);
      this.shape13.addBox(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape13, 0.8552113F, 0.0F, 0.0F);
      this.shape10 = new ModelRenderer(this, 0, 15);
      this.shape10.setRotationPoint(0.0F, -2.45F, -3.3F);
      this.shape10.addBox(-1.0F, -1.0F, -4.0F, 2, 2, 4, 0.0F);
      this.shape12 = new ModelRenderer(this, 8, 12);
      this.shape12.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape12.addBox(-1.0F, -4.0F, -1.0F, 2, 4, 1, 0.0F);
      this.setRotateAngle(this.shape12, 0.8552113F, 0.0F, 0.0F);
      this.shape15 = new ModelRenderer(this, 10, 0);
      this.shape15.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape15.addBox(-1.2F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.shape6 = new ModelRenderer(this, 0, 7);
      this.shape6.setRotationPoint(0.0F, 4.55F, 2.0F);
      this.shape6.addBox(-1.0F, -4.0F, -1.0F, 2, 4, 1, 0.0F);
      this.setRotateAngle(this.shape6, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape1.addChild(this.shape2);
      this.shape1.addChild(this.shape5);
      this.shape13.addChild(this.shape14);
      this.shape8.addChild(this.shape9);
      this.shape2.addChild(this.shape4);
      this.shape1.addChild(this.shape7);
      this.shape7.addChild(this.shape8);
      this.shape2.addChild(this.shape3);
      this.shape7.addChild(this.shape11);
      this.shape12.addChild(this.shape13);
      this.shape7.addChild(this.shape10);
      this.shape11.addChild(this.shape12);
      this.shape14.addChild(this.shape15);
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
