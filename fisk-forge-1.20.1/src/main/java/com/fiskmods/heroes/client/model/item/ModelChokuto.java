package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelChokuto extends ModelBase {
   public ModelRenderer blade1;
   public ModelRenderer blade2;
   public ModelRenderer blade3;
   public ModelRenderer blade4;
   public ModelRenderer blade5;
   public ModelRenderer blade6;
   public ModelRenderer guard;
   public ModelRenderer hilt;
   public ModelRenderer sword;

   public ModelChokuto() {
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.blade4 = new ModelRenderer(this, 0, 0);
      this.blade4.setRotationPoint(0.01F, -29.0F, -1.0F);
      this.blade4.addBox(0.0F, -1.0F, 0.0F, 0, 1, 1, 0.0F);
      this.setRotateAngle(this.blade4, -0.65798914F, 0.0F, 0.0F);
      this.guard = new ModelRenderer(this, 6, 0);
      this.guard.setRotationPoint(0.0F, -0.01F, 0.0F);
      this.guard.addBox(-2.5F, 0.0F, -3.0F, 5, 0, 6, 0.0F);
      this.blade5 = new ModelRenderer(this, 0, -1);
      this.blade5.setRotationPoint(0.0F, -0.5F, 0.0F);
      this.blade5.addBox(0.0F, -1.0F, 0.0F, 0, 1, 1, 0.0F);
      this.blade1 = new ModelRenderer(this, 6, -1);
      this.blade1.setRotationPoint(0.0F, 0.0F, 0.3F);
      this.blade1.addBox(0.0F, -29.0F, -1.0F, 0, 29, 1, 0.0F);
      this.sword = new ModelRenderer(this, 0, 0);
      this.sword.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.sword.addBox(0.0F, 0.0F, 0.0F, 0, 0, 0, 0.0F);
      this.hilt = new ModelRenderer(this, 0, 0);
      this.hilt.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.hilt.addBox(-0.5F, 0.0F, -1.0F, 1, 13, 2, 0.0F);
      this.blade3 = new ModelRenderer(this, 8, 0);
      this.blade3.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.blade3.addBox(-0.25F, -29.5F, -0.08F, 1, 30, 1, 0.0F);
      this.blade6 = new ModelRenderer(this, 4, -1);
      this.blade6.setRotationPoint(0.01F, -1.0F, 0.0F);
      this.blade6.addBox(0.0F, 0.0F, 0.0F, 0, 2, 1, 0.0F);
      this.setRotateAngle(this.blade6, 0.65798914F, 0.0F, 0.0F);
      this.blade2 = new ModelRenderer(this, 8, 0);
      this.blade2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.blade2.addBox(-0.25F, -29.5F, -0.42F, 1, 30, 1, 0.0F);
      this.setRotateAngle(this.blade2, 0.0F, (float) Math.PI, 0.0F);
      this.blade1.addChild(this.blade4);
      this.hilt.addChild(this.guard);
      this.blade4.addChild(this.blade5);
      this.sword.addChild(this.blade1);
      this.sword.addChild(this.hilt);
      this.blade1.addChild(this.blade3);
      this.blade5.addChild(this.blade6);
      this.blade1.addChild(this.blade2);
   }

   public void render() {
      this.sword.render(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
