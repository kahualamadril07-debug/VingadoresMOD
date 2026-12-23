package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelFreezeGrenade extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape6;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;

   public ModelFreezeGrenade() {
      this.field_78090_t = 64;
      this.field_78089_u = 32;
      this.shape2 = new ModelRenderer(this, 0, 11);
      this.shape2.func_78793_a(-1.5F, 0.0F, 0.0F);
      this.shape2.func_78790_a(-0.8F, -5.5F, -1.0F, 1, 12, 2, 0.0F);
      this.shape9 = new ModelRenderer(this, 10, 15);
      this.shape9.func_78793_a(0.0F, -2.7F, 0.0F);
      this.shape9.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 1, 2, 0.0F);
      this.shape5 = new ModelRenderer(this, 9, 0);
      this.shape5.func_78793_a(-1.0F, 3.0F, 0.0F);
      this.shape5.func_78790_a(0.0F, 0.0F, -1.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.shape5, 0.0F, 0.0F, (float) (-Math.PI / 4));
      this.shape4 = new ModelRenderer(this, 9, 0);
      this.shape4.func_78793_a(-1.0F, -3.0F, 0.0F);
      this.shape4.func_78790_a(0.0F, -1.0F, -1.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.shape4, 0.0F, 0.0F, (float) (Math.PI / 4));
      this.shape11 = new ModelRenderer(this, 0, 25);
      this.shape11.func_78793_a(0.0F, -0.4F, 0.0F);
      this.shape11.func_78790_a(0.0F, 0.0F, -1.0F, 2, 3, 2, 0.0F);
      this.shape10 = new ModelRenderer(this, 6, 18);
      this.shape10.func_78793_a(0.0F, -0.4F, 0.0F);
      this.shape10.func_78790_a(-1.0F, 0.0F, -2.0F, 2, 3, 4, 0.0F);
      this.shape7 = new ModelRenderer(this, 12, 0);
      this.shape7.func_78793_a(0.0F, -1.2F, 0.0F);
      this.shape7.func_78790_a(-1.5F, -0.5F, -1.5F, 3, 1, 3, 0.0F);
      this.shape3 = new ModelRenderer(this, 6, 11);
      this.shape3.func_78793_a(-0.5F, -0.5F, 0.0F);
      this.shape3.func_78790_a(-1.0F, -3.0F, -0.5F, 1, 6, 1, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape1.func_78790_a(-1.5F, 0.0F, -1.5F, 3, 8, 3, 0.0F);
      this.shape8 = new ModelRenderer(this, 10, 9);
      this.shape8.func_78793_a(0.0F, -2.0F, 0.0F);
      this.shape8.func_78790_a(-1.5F, -3.0F, -1.5F, 3, 3, 3, 0.0F);
      this.shape6 = new ModelRenderer(this, 12, 4);
      this.shape6.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape6.func_78790_a(-1.0F, -3.0F, -1.0F, 2, 3, 2, 0.0F);
      this.shape1.func_78792_a(this.shape2);
      this.shape8.func_78792_a(this.shape9);
      this.shape3.func_78792_a(this.shape5);
      this.shape3.func_78792_a(this.shape4);
      this.shape1.func_78792_a(this.shape11);
      this.shape1.func_78792_a(this.shape10);
      this.shape6.func_78792_a(this.shape7);
      this.shape2.func_78792_a(this.shape3);
      this.shape6.func_78792_a(this.shape8);
      this.shape1.func_78792_a(this.shape6);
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
