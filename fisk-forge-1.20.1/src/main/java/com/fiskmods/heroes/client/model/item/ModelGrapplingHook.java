package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelGrapplingHook extends ModelBase {
   public ModelRenderer main;
   public ModelRenderer extension1_1;
   public ModelRenderer extension2_1;
   public ModelRenderer extension3_1;
   public ModelRenderer extension1_2;
   public ModelRenderer extension1_3;
   public ModelRenderer extension2_2;
   public ModelRenderer extension2_3;
   public ModelRenderer extension3_2;
   public ModelRenderer extension3_3;

   public ModelGrapplingHook() {
      this.textureWidth = 64;
      this.textureHeight = 32;
      this.extension3_1 = new ModelRenderer(this, 4, 0);
      this.extension3_1.setRotationPoint(0.0F, 1.7F, 0.0F);
      this.extension3_1.addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.setRotateAngle(this.extension3_1, 0.0F, (float) (-Math.PI * 2.0 / 3.0), 0.0F);
      this.extension3_2 = new ModelRenderer(this, 0, 8);
      this.extension3_2.setRotationPoint(0.5F, -0.8F, -4.0F);
      this.extension3_2.addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension3_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension3_3 = new ModelRenderer(this, 0, 8);
      this.extension3_3.mirror = true;
      this.extension3_3.setRotationPoint(-0.5F, -0.8F, -4.0F);
      this.extension3_3.addBox(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension3_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension1_2 = new ModelRenderer(this, 0, 8);
      this.extension1_2.setRotationPoint(0.5F, -0.8F, -4.0F);
      this.extension1_2.addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension1_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension1_3 = new ModelRenderer(this, 0, 8);
      this.extension1_3.mirror = true;
      this.extension1_3.setRotationPoint(-0.5F, -0.8F, -4.0F);
      this.extension1_3.addBox(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension1_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension2_2 = new ModelRenderer(this, 0, 8);
      this.extension2_2.setRotationPoint(0.5F, -0.8F, -4.0F);
      this.extension2_2.addBox(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension2_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension2_1 = new ModelRenderer(this, 4, 0);
      this.extension2_1.setRotationPoint(0.0F, 1.7F, 0.0F);
      this.extension2_1.addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.setRotateAngle(this.extension2_1, 0.0F, (float) (Math.PI * 2.0 / 3.0), 0.0F);
      this.main = new ModelRenderer(this, 0, 0);
      this.main.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.main.addBox(-0.5F, 0.0F, -0.5F, 1, 5, 1, 0.0F);
      this.extension2_3 = new ModelRenderer(this, 0, 8);
      this.extension2_3.mirror = true;
      this.extension2_3.setRotationPoint(-0.5F, -0.8F, -4.0F);
      this.extension2_3.addBox(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension2_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension1_1 = new ModelRenderer(this, 4, 0);
      this.extension1_1.setRotationPoint(0.0F, 1.7F, 0.0F);
      this.extension1_1.addBox(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.main.addChild(this.extension3_1);
      this.extension3_1.addChild(this.extension3_2);
      this.extension3_1.addChild(this.extension3_3);
      this.extension1_1.addChild(this.extension1_2);
      this.extension1_1.addChild(this.extension1_3);
      this.extension2_1.addChild(this.extension2_2);
      this.main.addChild(this.extension2_1);
      this.extension2_1.addChild(this.extension2_3);
      this.main.addChild(this.extension1_1);
   }

   public void render(float grappleTimer) {
      ModelRenderer[] extensions1 = new ModelRenderer[]{this.extension1_1, this.extension2_1, this.extension3_1};
      ModelRenderer[] extensions2 = new ModelRenderer[]{this.extension1_2, this.extension2_2, this.extension3_2};
      extensions2 = new ModelRenderer[]{this.extension1_3, this.extension2_3, this.extension3_3};
      float f = 1.0F - grappleTimer;

      for (int i = 0; i < extensions1.length; i++) {
         extensions1[i].rotateAngleX = 0.5F + 1.2F * f;
      }

      this.main.render(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
