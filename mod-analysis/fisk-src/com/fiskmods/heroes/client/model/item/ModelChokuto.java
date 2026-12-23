package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelChokuto extends ModelBase {
   public ModelRenderer blade1;
   public ModelRenderer blade2;
   public ModelRenderer blade3;
   public ModelRenderer blade4;
   public ModelRenderer blade5;
   public ModelRenderer blade6;
   public ModelRenderer guard;
   public ModelRenderer hilt;
   public ModelRenderer sword;

   public ModelChokuto() {
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.blade4 = new ModelRenderer(this, 0, 0);
      this.blade4.func_78793_a(0.01F, -29.0F, -1.0F);
      this.blade4.func_78790_a(0.0F, -1.0F, 0.0F, 0, 1, 1, 0.0F);
      this.setRotateAngle(this.blade4, -0.65798914F, 0.0F, 0.0F);
      this.guard = new ModelRenderer(this, 6, 0);
      this.guard.func_78793_a(0.0F, -0.01F, 0.0F);
      this.guard.func_78790_a(-2.5F, 0.0F, -3.0F, 5, 0, 6, 0.0F);
      this.blade5 = new ModelRenderer(this, 0, -1);
      this.blade5.func_78793_a(0.0F, -0.5F, 0.0F);
      this.blade5.func_78790_a(0.0F, -1.0F, 0.0F, 0, 1, 1, 0.0F);
      this.blade1 = new ModelRenderer(this, 6, -1);
      this.blade1.func_78793_a(0.0F, 0.0F, 0.3F);
      this.blade1.func_78790_a(0.0F, -29.0F, -1.0F, 0, 29, 1, 0.0F);
      this.sword = new ModelRenderer(this, 0, 0);
      this.sword.func_78793_a(0.0F, 0.0F, 0.0F);
      this.sword.func_78790_a(0.0F, 0.0F, 0.0F, 0, 0, 0, 0.0F);
      this.hilt = new ModelRenderer(this, 0, 0);
      this.hilt.func_78793_a(0.0F, 0.0F, 0.0F);
      this.hilt.func_78790_a(-0.5F, 0.0F, -1.0F, 1, 13, 2, 0.0F);
      this.blade3 = new ModelRenderer(this, 8, 0);
      this.blade3.func_78793_a(0.0F, 0.0F, 0.0F);
      this.blade3.func_78790_a(-0.25F, -29.5F, -0.08F, 1, 30, 1, 0.0F);
      this.blade6 = new ModelRenderer(this, 4, -1);
      this.blade6.func_78793_a(0.01F, -1.0F, 0.0F);
      this.blade6.func_78790_a(0.0F, 0.0F, 0.0F, 0, 2, 1, 0.0F);
      this.setRotateAngle(this.blade6, 0.65798914F, 0.0F, 0.0F);
      this.blade2 = new ModelRenderer(this, 8, 0);
      this.blade2.func_78793_a(0.0F, 0.0F, 0.0F);
      this.blade2.func_78790_a(-0.25F, -29.5F, -0.42F, 1, 30, 1, 0.0F);
      this.setRotateAngle(this.blade2, 0.0F, (float) Math.PI, 0.0F);
      this.blade1.func_78792_a(this.blade4);
      this.hilt.func_78792_a(this.guard);
      this.blade4.func_78792_a(this.blade5);
      this.sword.func_78792_a(this.blade1);
      this.sword.func_78792_a(this.hilt);
      this.blade1.func_78792_a(this.blade3);
      this.blade5.func_78792_a(this.blade6);
      this.blade1.func_78792_a(this.blade2);
   }

   public void render() {
      this.sword.func_78785_a(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
