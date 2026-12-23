package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelBulletCasing extends ModelBase {
   public ModelRenderer shape1;

   public ModelBulletCasing() {
      this.textureWidth = 8;
      this.textureHeight = 4;
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-0.5F, -0.5F, -1.0F, 1, 1, 2, 0.0F);
   }

   public void render(float scale) {
      this.shape1.render(scale);
   }
}
