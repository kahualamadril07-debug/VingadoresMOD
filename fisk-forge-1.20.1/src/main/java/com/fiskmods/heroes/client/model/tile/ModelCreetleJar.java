package com.fiskmods.heroes.client.model.tile;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelCreetleJar extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;

   public ModelCreetleJar() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.shape2 = new ModelRenderer(this, 0, 24);
      this.shape2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape2.addBox(-4.0F, -2.0F, -4.0F, 8, 2, 8, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 12.0F, 0.0F);
      this.shape1.addBox(-6.0F, 0.0F, -6.0F, 12, 12, 12, 0.0F);
      this.shape1.addChild(this.shape2);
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
