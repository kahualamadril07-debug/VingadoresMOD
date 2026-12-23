package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

public class ModelGrapplingHook extends ModelBase {
   public ModelRenderer main;
   public ModelRenderer extension1_1;
   public ModelRenderer extension2_1;
   public ModelRenderer extension3_1;
   public ModelRenderer extension1_2;
   public ModelRenderer extension1_3;
   public ModelRenderer extension2_2;
   public ModelRenderer extension2_3;
   public ModelRenderer extension3_2;
   public ModelRenderer extension3_3;

   public ModelGrapplingHook() {
      this.field_78090_t = 64;
      this.field_78089_u = 32;
      this.extension3_1 = new ModelRenderer(this, 4, 0);
      this.extension3_1.func_78793_a(0.0F, 1.7F, 0.0F);
      this.extension3_1.func_78790_a(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.setRotateAngle(this.extension3_1, 0.0F, (float) (-Math.PI * 2.0 / 3.0), 0.0F);
      this.extension3_2 = new ModelRenderer(this, 0, 8);
      this.extension3_2.func_78793_a(0.5F, -0.8F, -4.0F);
      this.extension3_2.func_78790_a(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension3_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension3_3 = new ModelRenderer(this, 0, 8);
      this.extension3_3.field_78809_i = true;
      this.extension3_3.func_78793_a(-0.5F, -0.8F, -4.0F);
      this.extension3_3.func_78790_a(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension3_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension1_2 = new ModelRenderer(this, 0, 8);
      this.extension1_2.func_78793_a(0.5F, -0.8F, -4.0F);
      this.extension1_2.func_78790_a(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension1_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension1_3 = new ModelRenderer(this, 0, 8);
      this.extension1_3.field_78809_i = true;
      this.extension1_3.func_78793_a(-0.5F, -0.8F, -4.0F);
      this.extension1_3.func_78790_a(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension1_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension2_2 = new ModelRenderer(this, 0, 8);
      this.extension2_2.func_78793_a(0.5F, -0.8F, -4.0F);
      this.extension2_2.func_78790_a(-1.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension2_2, (float) (Math.PI / 6), 0.61086524F, (float) (Math.PI / 6));
      this.extension2_1 = new ModelRenderer(this, 4, 0);
      this.extension2_1.func_78793_a(0.0F, 1.7F, 0.0F);
      this.extension2_1.func_78790_a(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.setRotateAngle(this.extension2_1, 0.0F, (float) (Math.PI * 2.0 / 3.0), 0.0F);
      this.main = new ModelRenderer(this, 0, 0);
      this.main.func_78793_a(0.0F, 0.0F, 0.0F);
      this.main.func_78790_a(-0.5F, 0.0F, -0.5F, 1, 5, 1, 0.0F);
      this.extension2_3 = new ModelRenderer(this, 0, 8);
      this.extension2_3.field_78809_i = true;
      this.extension2_3.func_78793_a(-0.5F, -0.8F, -4.0F);
      this.extension2_3.func_78790_a(0.0F, 0.0F, 0.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.extension2_3, (float) (Math.PI / 6), -0.61086524F, (float) (-Math.PI / 6));
      this.extension1_1 = new ModelRenderer(this, 4, 0);
      this.extension1_1.func_78793_a(0.0F, 1.7F, 0.0F);
      this.extension1_1.func_78790_a(-0.5F, -1.0F, -4.0F, 1, 1, 4, 0.0F);
      this.main.func_78792_a(this.extension3_1);
      this.extension3_1.func_78792_a(this.extension3_2);
      this.extension3_1.func_78792_a(this.extension3_3);
      this.extension1_1.func_78792_a(this.extension1_2);
      this.extension1_1.func_78792_a(this.extension1_3);
      this.extension2_1.func_78792_a(this.extension2_2);
      this.main.func_78792_a(this.extension2_1);
      this.extension2_1.func_78792_a(this.extension2_3);
      this.main.func_78792_a(this.extension1_1);
   }

   public void render(float grappleTimer) {
      ModelRenderer[] extensions1 = new ModelRenderer[]{this.extension1_1, this.extension2_1, this.extension3_1};
      ModelRenderer[] extensions2 = new ModelRenderer[]{this.extension1_2, this.extension2_2, this.extension3_2};
      extensions2 = new ModelRenderer[]{this.extension1_3, this.extension2_3, this.extension3_3};
      float f = 1.0F - grappleTimer;

      for (int i = 0; i < extensions1.length; i++) {
         extensions1[i].field_78795_f = 0.5F + 1.2F * f;
      }

      this.main.func_78785_a(0.0625F);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
