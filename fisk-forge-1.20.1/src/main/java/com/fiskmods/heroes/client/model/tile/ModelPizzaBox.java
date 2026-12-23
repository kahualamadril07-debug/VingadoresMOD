package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelPizzaBox extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelPizzaBox() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.shape8 = new ModelRenderer(this, "shape8").setTextureOffset(0, 2);
      this.shape8.setRotationPoint(-7.0F, 0.0F, 0.0F);
      this.shape8.addBox(0.0F, -2.0F, -7.0F, 0, 2, 14, 0.0F);
      this.setRotateAngle(this.shape8, 0.0F, 0.0F, -0.08726646F);
      this.shape11 = new ModelRenderer(this, "shape11").setTextureOffset(28, 18);
      this.shape11.mirror = true;
      this.shape11.setRotationPoint(0.0F, 0.0F, 7.0F);
      this.shape11.addBox(-2.0F, -2.0F, 0.0F, 2, 2, 0, 0.0F);
      this.setRotateAngle(this.shape11, 0.0F, -0.08726646F, 0.0F);
      this.shape3 = new ModelRenderer(this, "shape3").setTextureOffset(0, 18);
      this.shape3.setRotationPoint(0.0F, 0.0F, 7.0F);
      this.shape3.addBox(-7.0F, -2.0F, 0.0F, 14, 2, 0, 0.0F);
      this.setRotateAngle(this.shape3, -1.2217305F, 0.0F, 0.0F);
      this.shape2 = new ModelRenderer(this, "shape2").setTextureOffset(0, 14);
      this.shape2.setRotationPoint(0.0F, 0.0F, -7.0F);
      this.shape2.addBox(-7.0F, -2.0F, 0.0F, 14, 2, 0, 0.0F);
      this.shape10 = new ModelRenderer(this, "shape10").setTextureOffset(0, 2);
      this.shape10.mirror = true;
      this.shape10.setRotationPoint(7.0F, 0.0F, 0.0F);
      this.shape10.addBox(0.0F, -2.0F, -7.0F, 0, 2, 14, 0.0F);
      this.setRotateAngle(this.shape10, 0.0F, 0.0F, 0.08726646F);
      this.shape4 = new ModelRenderer(this, "shape4").setTextureOffset(14, 0);
      this.shape4.setRotationPoint(0.0F, -2.0F, 0.0F);
      this.shape4.addBox(-7.0F, 0.0F, -14.0F, 14, 0, 14, 0.0F);
      this.setRotateAngle(this.shape4, -0.61086524F, 0.0F, 0.0F);
      this.shape9 = new ModelRenderer(this, "shape9").setTextureOffset(28, 18);
      this.shape9.setRotationPoint(0.0F, 0.0F, 7.0F);
      this.shape9.addBox(0.0F, -2.0F, 0.0F, 2, 2, 0, 0.0F);
      this.setRotateAngle(this.shape9, 0.0F, 0.08726646F, 0.0F);
      this.shape1 = new ModelRenderer(this, "shape1").setTextureOffset(-14, 0);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-7.0F, 0.0F, -7.0F, 14, 0, 14, 0.0F);
      this.shape5 = new ModelRenderer(this, "shape5").setTextureOffset(28, 2);
      this.shape5.setRotationPoint(-7.0F, 0.0F, 0.0F);
      this.shape5.addBox(0.0F, 0.0F, -14.0F, 0, 2, 14, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, 0.0F, (float) (Math.PI / 18));
      this.shape6 = new ModelRenderer(this, "shape6").setTextureOffset(28, 2);
      this.shape6.mirror = true;
      this.shape6.setRotationPoint(7.0F, 0.0F, 0.0F);
      this.shape6.addBox(0.0F, 0.0F, -14.0F, 0, 2, 14, 0.0F);
      this.setRotateAngle(this.shape6, 0.0F, 0.0F, (float) (-Math.PI / 18));
      this.shape7 = new ModelRenderer(this, "shape7").setTextureOffset(28, 14);
      this.shape7.setRotationPoint(0.0F, 0.0F, -14.0F);
      this.shape7.addBox(-7.0F, 0.0F, 0.0F, 14, 2, 0, 0.0F);
      this.setRotateAngle(this.shape7, (float) (Math.PI / 18), 0.0F, 0.0F);
      this.shape1.addChild(this.shape8);
      this.shape10.addChild(this.shape11);
      this.shape1.addChild(this.shape3);
      this.shape1.addChild(this.shape2);
      this.shape1.addChild(this.shape10);
      this.shape3.addChild(this.shape4);
      this.shape8.addChild(this.shape9);
      this.shape4.addChild(this.shape5);
      this.shape4.addChild(this.shape6);
      this.shape4.addChild(this.shape7);
   }

   public void render(float timer, float scale) {
      this.shape3.rotateAngleX = -1.2217305F * timer;
      this.shape4.rotateAngleX = -0.61086524F * timer;
      this.shape8.rotateAngleZ = -0.08726646F * timer;
      this.shape10.rotateAngleZ = 0.08726646F * timer;
      this.shape5.rotateAngleZ = FiskMath.lerp(-0.08726646F, (float) (Math.PI / 18), timer);
      this.shape6.rotateAngleZ = FiskMath.lerp(0.08726646F, (float) (-Math.PI / 18), timer);
      this.shape1.render(scale);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
