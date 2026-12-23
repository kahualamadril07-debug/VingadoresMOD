package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelGrapplingGun extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;
   public ModelRenderer shape4;
   public ModelRenderer shape5;
   public ModelRenderer shape6;
   public ModelRenderer shape7;
   public ModelRenderer shape8;
   public ModelRenderer shape9;
   public ModelRenderer shape10;
   public ModelRenderer shape11;
   public ModelRenderer shape12;
   public ModelRenderer shape13;
   public ModelRenderer shape14;
   public ModelRenderer shape15;

   public ModelGrapplingGun() {
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.shape2 = new ModelRenderer(this, 0, 12);
      this.shape2.func_78793_a(0.0F, 5.0F, 0.4F);
      this.shape2.func_78790_a(-1.0F, -2.0F, -1.0F, 2, 2, 1, 0.0F);
      this.shape5 = new ModelRenderer(this, 7, 6);
      this.shape5.func_78793_a(0.0F, -0.5F, -0.3F);
      this.shape5.func_78790_a(-0.5F, 0.0F, 0.0F, 1, 2, 1, 0.0F);
      this.setRotateAngle(this.shape5, -0.33161256F, 0.0F, 0.0F);
      this.shape14 = new ModelRenderer(this, 10, 0);
      this.shape14.field_78809_i = true;
      this.shape14.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape14.func_78790_a(-0.8F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.shape9 = new ModelRenderer(this, 5, 17);
      this.shape9.func_78793_a(0.0F, 0.0F, -2.0F);
      this.shape9.func_78790_a(-1.0F, -2.0F, -7.0F, 2, 2, 7, 0.0F);
      this.setRotateAngle(this.shape9, -0.33161256F, 0.0F, 0.0F);
      this.shape4 = new ModelRenderer(this, 6, 0);
      this.shape4.func_78793_a(0.0F, 0.0F, -1.0F);
      this.shape4.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 1, 1, 0.0F);
      this.setRotateAngle(this.shape4, (float) (-Math.PI / 9), 0.0F, 0.0F);
      this.shape7 = new ModelRenderer(this, 6, 4);
      this.shape7.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape7.func_78790_a(-1.5F, -3.0F, -3.9F, 3, 3, 5, 0.0F);
      this.setRotateAngle(this.shape7, (float) (-Math.PI * 2.0 / 9.0), 0.0F, 0.0F);
      this.shape8 = new ModelRenderer(this, 0, 21);
      this.shape8.func_78793_a(0.0F, 0.0F, 0.5F);
      this.shape8.func_78790_a(-1.0F, -1.0F, -2.0F, 2, 1, 2, 0.0F);
      this.setRotateAngle(this.shape8, 0.33161256F, 0.0F, 0.0F);
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape1.func_78790_a(-1.0F, 0.0F, 0.0F, 2, 5, 2, 0.0F);
      this.setRotateAngle(this.shape1, (float) (Math.PI * 2.0 / 9.0), 0.0F, 0.0F);
      this.shape3 = new ModelRenderer(this, 17, 6);
      this.shape3.func_78793_a(0.0F, -2.0F, -1.0F);
      this.shape3.func_78790_a(-1.0F, -2.0F, 0.0F, 2, 2, 1, 0.0F);
      this.setRotateAngle(this.shape3, -0.33161256F, 0.0F, 0.0F);
      this.shape11 = new ModelRenderer(this, 14, 12);
      this.shape11.func_78793_a(0.0F, -3.7F, 0.7F);
      this.shape11.func_78790_a(-1.0F, 0.0F, -2.0F, 2, 3, 2, 0.0F);
      this.setRotateAngle(this.shape11, 0.715585F, 0.0F, 0.0F);
      this.shape13 = new ModelRenderer(this, 10, 0);
      this.shape13.func_78793_a(0.0F, 0.3F, -1.3F);
      this.shape13.func_78790_a(-1.0F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.setRotateAngle(this.shape13, 0.8552113F, 0.0F, 0.0F);
      this.shape10 = new ModelRenderer(this, 0, 15);
      this.shape10.func_78793_a(0.0F, -2.45F, -3.3F);
      this.shape10.func_78790_a(-1.0F, -1.0F, -4.0F, 2, 2, 4, 0.0F);
      this.shape12 = new ModelRenderer(this, 8, 12);
      this.shape12.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape12.func_78790_a(-1.0F, -4.0F, -1.0F, 2, 4, 1, 0.0F);
      this.setRotateAngle(this.shape12, 0.8552113F, 0.0F, 0.0F);
      this.shape15 = new ModelRenderer(this, 10, 0);
      this.shape15.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape15.func_78790_a(-1.2F, -1.0F, -1.0F, 2, 2, 2, 0.0F);
      this.shape6 = new ModelRenderer(this, 0, 7);
      this.shape6.func_78793_a(0.0F, 4.55F, 2.0F);
      this.shape6.func_78790_a(-1.0F, -4.0F, -1.0F, 2, 4, 1, 0.0F);
      this.setRotateAngle(this.shape6, (float) (-Math.PI / 18), 0.0F, 0.0F);
      this.shape1.func_78792_a(this.shape2);
      this.shape1.func_78792_a(this.shape5);
      this.shape13.func_78792_a(this.shape14);
      this.shape8.func_78792_a(this.shape9);
      this.shape2.func_78792_a(this.shape4);
      this.shape1.func_78792_a(this.shape7);
      this.shape7.func_78792_a(this.shape8);
      this.shape2.func_78792_a(this.shape3);
      this.shape7.func_78792_a(this.shape11);
      this.shape12.func_78792_a(this.shape13);
      this.shape7.func_78792_a(this.shape10);
      this.shape11.func_78792_a(this.shape12);
      this.shape14.func_78792_a(this.shape15);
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
