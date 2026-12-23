package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelBoxingGlove extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape6;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape7;

   public ModelBoxingGlove() {
      this.field_78090_t = 64;
      this.field_78089_u = 32;
      this.shape2 = new ModelRenderer(this, 46, 0);
      this.shape2.func_78793_a(0.0F, -3.0F, 0.0F);
      this.shape2.func_78790_a(-2.0F, -4.0F, -2.5F, 4, 4, 5, 0.0F);
      this.shape7 = new ModelRenderer(this, 43, 0);
      this.shape7.func_78793_a(0.0F, -2.0F, -1.0F);
      this.shape7.func_78790_a(-1.0F, -3.0F, 0.0F, 2, 3, 2, 0.0F);
      this.setRotateAngle(this.shape7, (float) (-Math.PI / 4), 0.0F, 0.0F);
      this.shape6 = new ModelRenderer(this, 46, 9);
      this.shape6.func_78793_a(-1.0F, 0.0F, -1.5F);
      this.shape6.func_78790_a(-1.0F, -2.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape6, (float) (Math.PI * 2.0 / 9.0), (float) (Math.PI / 9), (float) (-Math.PI / 9));
      this.shape1 = new ModelRenderer(this, 50, 9);
      this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape1.func_78790_a(-1.5F, -3.0F, -2.0F, 3, 3, 4, 0.0F);
      this.shape3 = new ModelRenderer(this, 50, 16);
      this.shape3.func_78793_a(2.0F, -4.0F, 0.0F);
      this.shape3.func_78790_a(-2.0F, -2.0F, -2.5F, 2, 2, 5, 0.0F);
      this.setRotateAngle(this.shape3, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0));
      this.shape5 = new ModelRenderer(this, 50, 23);
      this.shape5.func_78793_a(0.0F, -2.0F, 0.0F);
      this.shape5.func_78790_a(-2.0F, -2.0F, -2.5F, 2, 2, 5, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, 0.0F, -0.80285144F);
      this.shape4 = new ModelRenderer(this, 43, 13);
      this.shape4.func_78793_a(0.0F, -2.0F, 0.0F);
      this.shape4.func_78790_a(-1.0F, -2.0F, -2.5F, 1, 2, 5, 0.0F);
      this.setRotateAngle(this.shape4, 0.0F, 0.0F, (float) (-Math.PI / 4));
      this.shape1.func_78792_a(this.shape2);
      this.shape6.func_78792_a(this.shape7);
      this.shape2.func_78792_a(this.shape6);
      this.shape2.func_78792_a(this.shape3);
      this.shape4.func_78792_a(this.shape5);
      this.shape3.func_78792_a(this.shape4);
   }

   public void render() {
      this.shape1.func_78785_a(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
