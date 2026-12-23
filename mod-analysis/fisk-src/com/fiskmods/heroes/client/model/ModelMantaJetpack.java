package com.fiskmods.heroes.client.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelMantaJetpack extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape12;
   public ModelRenderer shape13;
   public ModelRenderer shape14;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelMantaJetpack() {
      this.field_78090_t = 32;
      this.field_78089_u = 16;
      this.shape8 = new ModelRenderer(this, 8, 3);
      this.shape8.func_78793_a(0.0F, 0.0F, 2.0F);
      this.shape8.func_78790_a(-1.49F, 0.0F, -1.0F, 3, 2, 1, 0.0F);
      this.setRotateAngle(this.shape8, (float) (-Math.PI / 6), 0.0F, 0.0F);
      this.shape5 = new ModelRenderer(this, 6, 8);
      this.shape5.func_78793_a(0.0F, 2.0F, 0.0F);
      this.shape5.func_78790_a(-1.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape5, (float) (-Math.PI / 6), 0.0F, 0.0F);
      this.shape9 = new ModelRenderer(this, 16, 0);
      this.shape9.func_78793_a(-2.2F, -1.0F, 1.6F);
      this.shape9.func_78790_a(-3.0F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
      this.setRotateAngle(this.shape9, (float) (Math.PI / 18), (float) (Math.PI / 10), (float) (Math.PI / 18));
      this.shape6 = new ModelRenderer(this, 6, 11);
      this.shape6.func_78793_a(0.0F, 2.0F, -1.0F);
      this.shape6.func_78790_a(-1.0F, 0.0F, 0.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape6, 0.38397244F, 0.0F, 0.0F);
      this.shape7 = new ModelRenderer(this, 8, 0);
      this.shape7.func_78793_a(0.0F, -1.7F, 2.1F);
      this.shape7.func_78790_a(-1.49F, -2.0F, -1.0F, 3, 2, 1, 0.0F);
      this.setRotateAngle(this.shape7, 0.5061455F, 0.0F, 0.0F);
      this.shape13 = new ModelRenderer(this, 12, 8);
      this.shape13.field_78809_i = true;
      this.shape13.func_78793_a(1.5F, 1.3F, 0.0F);
      this.shape13.func_78790_a(-1.0F, 0.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape11 = new ModelRenderer(this, 18, 6);
      this.shape11.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape11.func_78790_a(-0.5F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape11, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape3 = new ModelRenderer(this, 0, 11);
      this.shape3.func_78793_a(0.0F, -1.6F, 2.6F);
      this.shape3.func_78790_a(-1.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape3, -0.10471976F, 0.0F, 0.0F);
      this.shape12 = new ModelRenderer(this, 16, 0);
      this.shape12.field_78809_i = true;
      this.shape12.func_78793_a(2.2F, -1.0F, 1.6F);
      this.shape12.func_78790_a(0.0F, -1.5F, -1.5F, 3, 3, 3, 0.0F);
      this.setRotateAngle(this.shape12, (float) (Math.PI / 18), (float) (-Math.PI / 10), (float) (-Math.PI / 18));
      this.shape4 = new ModelRenderer(this, 0, 8);
      this.shape4.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape4.func_78790_a(-1.0F, -2.0F, -1.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape4, 0.6632251F, 0.0F, 0.0F);
      this.shape2 = new ModelRenderer(this, 8, 6);
      this.shape2.func_78793_a(0.0F, 4.0F, 1.0F);
      this.shape2.func_78790_a(-1.5F, 0.0F, -1.0F, 3, 1, 1, 0.0F);
      this.setRotateAngle(this.shape2, (float) (-Math.PI / 4), 0.0F, 0.0F);
      this.shape10 = new ModelRenderer(this, 12, 8);
      this.shape10.func_78793_a(-1.5F, 1.3F, 0.0F);
      this.shape10.func_78790_a(-1.0F, 0.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape14 = new ModelRenderer(this, 18, 6);
      this.shape14.field_78809_i = true;
      this.shape14.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape14.func_78790_a(-1.5F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape14, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 3.3F, 1.9F);
      this.shape1.func_78790_a(-1.5F, -3.0F, 0.0F, 3, 7, 1, 0.0F);
      this.shape1.func_78792_a(this.shape8);
      this.shape3.func_78792_a(this.shape5);
      this.shape1.func_78792_a(this.shape9);
      this.shape5.func_78792_a(this.shape6);
      this.shape1.func_78792_a(this.shape7);
      this.shape12.func_78792_a(this.shape13);
      this.shape9.func_78792_a(this.shape11);
      this.shape1.func_78792_a(this.shape3);
      this.shape1.func_78792_a(this.shape12);
      this.shape3.func_78792_a(this.shape4);
      this.shape1.func_78792_a(this.shape2);
      this.shape9.func_78792_a(this.shape10);
      this.shape12.func_78792_a(this.shape14);
   }

   public void render(float scale) {
      this.shape1.func_78785_a(scale);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
