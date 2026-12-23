package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;

public class ModelGrenade extends ModelBase {
   private final ModelRenderer bb_main;
   private final ModelRenderer cube_r1;
   private final ModelRenderer cube_r2;
   private final ModelRenderer cube_r3;

   public ModelGrenade() {
      this.field_78090_t = 8;
      this.field_78089_u = 8;
      this.bb_main = new ModelRenderer(this);
      this.bb_main.func_78793_a(0.0F, 24.0F, 0.0F);
      this.bb_main.field_78804_l.add(new ModelBox(this.bb_main, 0, 0, -0.5F, -3.0F, -0.5F, 1, 3, 1, 0.0F));
      this.bb_main.field_78804_l.add(new ModelBox(this.bb_main, 0, 4, -0.5039F, -1.8F, -0.5039F, 1, 2, 1, 0.1F));
      this.cube_r1 = new ModelRenderer(this);
      this.cube_r1.func_78793_a(0.0F, -3.3834F, 0.6725F);
      this.bb_main.func_78792_a(this.cube_r1);
      this.setRotationAngle(this.cube_r1, -1.3963F, 0.0F, 0.0F);
      this.cube_r1.field_78804_l.add(new ModelBox(this.cube_r1, 2, 1, -0.5F, 0.0F, 0.0F, 1, 0, 2, 0.0F));
      this.cube_r2 = new ModelRenderer(this);
      this.cube_r2.func_78793_a(0.0F, -3.0F, -0.25F);
      this.bb_main.func_78792_a(this.cube_r2);
      this.setRotationAngle(this.cube_r2, 0.3927F, 0.0F, 0.0F);
      this.cube_r2.field_78804_l.add(new ModelBox(this.cube_r2, 2, 0, -0.5F, 0.0F, 0.0F, 1, 0, 1, 0.0F));
      this.cube_r3 = new ModelRenderer(this);
      this.cube_r3.func_78793_a(0.0F, -2.0F, 0.0F);
      this.bb_main.func_78792_a(this.cube_r3);
      this.setRotationAngle(this.cube_r3, 0.0F, 0.0F, -3.1416F);
      this.cube_r3.field_78804_l.add(new ModelBox(this.cube_r3, 0, 4, -0.5F, -0.8F, -0.5F, 1, 2, 1, 0.1F));
   }

   public void render() {
      this.bb_main.func_78785_a(0.0625F);
   }

   public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
