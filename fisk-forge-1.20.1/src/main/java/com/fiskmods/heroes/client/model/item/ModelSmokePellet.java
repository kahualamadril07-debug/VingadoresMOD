package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelSmokePellet extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;

   public ModelSmokePellet() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.shape4 = new ModelRenderer(this, 8, 0);
      this.shape4.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape4.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.setRotateAngle(this.shape4, 0.0F, (float) (-Math.PI / 2), 0.0F);
      this.shape3 = new ModelRenderer(this, 24, 0);
      this.shape3.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape3.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.setRotateAngle(this.shape3, 0.0F, (float) (Math.PI / 2), 0.0F);
      this.shape7 = new ModelRenderer(this, 20, 4);
      this.shape7.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape7.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.setRotateAngle(this.shape7, (float) (Math.PI / 2), 0.0F, 0.0F);
      this.shape6 = new ModelRenderer(this, 12, 4);
      this.shape6.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape6.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.setRotateAngle(this.shape6, (float) (-Math.PI / 2), 0.0F, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 4);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-2.0F, -2.0F, -2.0F, 4, 4, 4, 0.0F);
      this.shape2 = new ModelRenderer(this, 0, 0);
      this.shape2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape2.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.shape5 = new ModelRenderer(this, 16, 0);
      this.shape5.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape5.addBox(-1.5F, -1.5F, -2.5F, 3, 3, 1, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, (float) Math.PI, 0.0F);
      this.shape1.addChild(this.shape4);
      this.shape1.addChild(this.shape3);
      this.shape1.addChild(this.shape7);
      this.shape1.addChild(this.shape6);
      this.shape1.addChild(this.shape2);
      this.shape1.addChild(this.shape5);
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
