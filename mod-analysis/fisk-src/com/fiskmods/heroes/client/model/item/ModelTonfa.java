package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelTonfa extends ModelBase {
   public ModelRenderer handle;
   public ModelRenderer stick;

   public ModelTonfa() {
      this.field_78090_t = 32;
      this.field_78089_u = 16;
      this.handle = new ModelRenderer(this, 0, 0);
      this.handle.func_78793_a(0.0F, 0.0F, 0.0F);
      this.handle.func_78790_a(-0.5F, -3.0F, -0.5F, 1, 3, 1, 0.0F);
      this.stick = new ModelRenderer(this, 0, 0);
      this.stick.func_78793_a(0.0F, 0.0F, 0.0F);
      this.stick.func_78790_a(-0.5F, 0.0F, -7.5F, 1, 1, 11, 0.0F);
      this.handle.func_78792_a(this.stick);
   }

   public void render() {
      this.handle.func_78785_a(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
