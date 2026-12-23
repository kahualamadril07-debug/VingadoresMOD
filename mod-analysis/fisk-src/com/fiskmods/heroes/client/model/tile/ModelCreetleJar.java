package com.fiskmods.heroes.client.model.tile;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelCreetleJar extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;

   public ModelCreetleJar() {
      this.field_78090_t = 64;
      this.field_78089_u = 64;
      this.shape2 = new ModelRenderer(this, 0, 24);
      this.shape2.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape2.func_78790_a(-4.0F, -2.0F, -4.0F, 8, 2, 8, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 12.0F, 0.0F);
      this.shape1.func_78790_a(-6.0F, 0.0F, -6.0F, 12, 12, 12, 0.0F);
      this.shape1.func_78792_a(this.shape2);
   }

   public void render(float f5) {
      this.shape1.func_78785_a(f5);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
