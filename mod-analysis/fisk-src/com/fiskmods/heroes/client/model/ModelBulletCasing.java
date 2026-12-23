package com.fiskmods.heroes.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelBulletCasing extends ModelBase {
   public ModelRenderer shape1;

   public ModelBulletCasing() {
      this.field_78090_t = 8;
      this.field_78089_u = 4;
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape1.func_78790_a(-0.5F, -0.5F, -1.0F, 1, 1, 2, 0.0F);
   }

   public void render(float scale) {
      this.shape1.func_78785_a(scale);
   }
}
