package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelTonfa extends ModelBase {
   public ModelRenderer handle;
   public ModelRenderer stick;

   public ModelTonfa() {
      this.textureWidth = 32;
      this.textureHeight = 16;
      this.handle = new ModelRenderer(this, 0, 0);
      this.handle.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.handle.addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1, 0.0F);
      this.stick = new ModelRenderer(this, 0, 0);
      this.stick.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.stick.addBox(-0.5F, 0.0F, -7.5F, 1, 1, 11, 0.0F);
      this.handle.addChild(this.stick);
   }

   public void render() {
      this.handle.render(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
