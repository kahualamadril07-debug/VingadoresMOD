package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;

public class ModelDesertEagle extends ModelBase {
   public final ModelRenderer chamber;
   public final ModelRenderer hammer;
   public final ModelRenderer root;
   private final ModelRenderer shape12;
   private final ModelRenderer shape12_1;
   private final ModelRenderer shape12_2;
   private final ModelRenderer shape12_3;
   private final ModelRenderer shape12_4;
   private final ModelRenderer shape12_5;
   private final ModelRenderer shape12_6;
   private final ModelRenderer shape12_7;
   private final ModelRenderer shape14;
   private final ModelRenderer shape18;
   private final ModelRenderer shape19;
   private final ModelRenderer shape19_1;
   private final ModelRenderer shape19_2;
   private final ModelRenderer shape19_3;
   private final ModelRenderer shape19_4;
   private final ModelRenderer shape19_5;
   private final ModelRenderer shape19_6;
   private final ModelRenderer shape19_7;
   private final ModelRenderer shape27;
   private final ModelRenderer shape27_1;
   private final ModelRenderer shape29;
   private final ModelRenderer shape29_1;
   private final ModelRenderer shape9;
   private final ModelRenderer shape9_1;

   public ModelDesertEagle() {
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.root = new ModelRenderer(this);
      this.root.func_78793_a(0.0F, -0.7F, 0.0F);
      this.addBox(this.root, 0, 0, 0.0F, -0.25F, -7.0F, 0, 0, 0, 0.0F, false);
      this.shape27 = new ModelRenderer(this);
      this.shape27.func_78793_a(0.0F, -0.25F, 2.0F);
      this.root.func_78792_a(this.shape27);
      this.setRotateAngle(this.shape27, -0.7854F, 0.0F, 0.0F);
      this.addBox(this.shape27, 13, 0, -0.9F, 0.0F, -1.0F, 1, 2, 1, 0.0F, true);
      this.shape27_1 = new ModelRenderer(this);
      this.shape27_1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape27.func_78792_a(this.shape27_1);
      this.addBox(this.shape27_1, 13, 0, -0.2F, 0.0F, -1.0F, 1, 2, 1, 0.0F, false);
      this.shape12 = new ModelRenderer(this);
      this.shape12.func_78793_a(1.0F, -2.05F, -2.3F);
      this.root.func_78792_a(this.shape12);
      this.addBox(this.shape12, 0, 22, -2.0F, 0.0F, -5.0F, 2, 2, 1, 0.0F, false);
      this.shape12_1 = new ModelRenderer(this);
      this.shape12_1.func_78793_a(-0.5F, -0.1F, -5.5F);
      this.shape12.func_78792_a(this.shape12_1);
      this.addBox(this.shape12_1, 0, 17, -1.0F, 0.0F, 0.0F, 1, 1, 8, 0.0F, false);
      this.addBox(this.shape12_1, 7, 25, -1.0F, 0.0F, 6.5F, 1, 1, 0, 0.0F, false);
      this.shape14 = new ModelRenderer(this);
      this.shape14.func_78793_a(0.0F, 1.0F, 0.0F);
      this.shape12_1.func_78792_a(this.shape14);
      this.setRotateAngle(this.shape14, 0.5236F, 0.0F, 0.0F);
      this.addBox(this.shape14, 0, 8, -1.0F, 0.0F, 0.0F, 1, 1, 1, 0.0F, false);
      this.shape12_2 = new ModelRenderer(this);
      this.shape12_2.func_78793_a(-0.4F, 0.2F, 1.5F);
      this.shape12_1.func_78792_a(this.shape12_2);
      this.addBox(this.shape12_2, 0, 6, -1.0F, 0.0F, 0.0F, 1, 1, 5, 0.0F, true);
      this.shape12_3 = new ModelRenderer(this);
      this.shape12_3.func_78793_a(-0.6F, 0.2F, 1.5F);
      this.shape12_1.func_78792_a(this.shape12_3);
      this.addBox(this.shape12_3, 0, 6, 0.0F, 0.0F, 0.0F, 1, 1, 5, 0.0F, false);
      this.shape12_4 = new ModelRenderer(this);
      this.shape12_4.func_78793_a(0.0F, 1.4F, 1.0F);
      this.shape12_1.func_78792_a(this.shape12_4);
      this.addBox(this.shape12_4, 0, 0, -1.0F, 0.0F, 0.0F, 1, 1, 4, 0.0F, false);
      this.addBox(this.shape12_4, 0, 0, -1.0F, -1.0F, 0.0F, 1, 1, 4, 0.0F, false);
      this.addBox(this.shape12_4, 0, 0, -1.0F, -0.4063F, 4.0F, 1, 1, 4, 0.0F, false);
      this.shape12_5 = new ModelRenderer(this);
      this.shape12_5.func_78793_a(0.0F, 0.0F, 1.0F);
      this.shape12.func_78792_a(this.shape12_5);
      this.hammer = new ModelRenderer(this);
      this.hammer.func_78793_a(-1.0F, 1.45F, 3.0F);
      this.shape12_5.func_78792_a(this.hammer);
      this.setRotateAngle(this.hammer, -0.5236F, 0.0F, 0.0F);
      this.addBox(this.hammer, 13, 3, -0.5F, -0.8817F, -0.65F, 1, 1, 1, 0.0F, false);
      this.shape29_1 = new ModelRenderer(this);
      this.shape29_1.func_78793_a(-1.0F, -0.4F, -4.97F);
      this.shape12_5.func_78792_a(this.shape29_1);
      this.setRotateAngle(this.shape29_1, 0.0F, 0.0F, -0.7854F);
      this.addBox(this.shape29_1, 9, 0, -1.0F, 0.0F, -1.0F, 1, 1, 1, 0.0F, false);
      this.shape12_6 = new ModelRenderer(this);
      this.shape12_6.func_78793_a(-2.0F, 0.0F, 0.0F);
      this.shape12_5.func_78792_a(this.shape12_6);
      this.shape12_7 = new ModelRenderer(this);
      this.shape12_7.func_78793_a(0.0F, 1.0F, -4.0F);
      this.shape12.func_78792_a(this.shape12_7);
      this.chamber = new ModelRenderer(this);
      this.chamber.func_78793_a(-1.0F, 24.8F, -0.7F);
      this.shape12_7.func_78792_a(this.chamber);
      this.addBox(this.chamber, 10, 20, -0.95F, -25.8F, 5.7F, 2, 2, 3, 0.0F, false);
      this.addBox(this.chamber, 10, 20, -1.05F, -25.8F, 5.7F, 2, 2, 3, 0.0F, true);
      this.addBox(this.chamber, 7, 5, -1.0F, -24.8F, 0.7F, 2, 1, 5, 0.0F, false);
      this.addBox(this.chamber, 20, 23, -0.5F, -25.8961F, 5.6883F, 1, 1, 2, 0.0F, false);
      this.shape29 = new ModelRenderer(this);
      this.shape29.func_78793_a(0.5F, -26.1F, 7.2F);
      this.chamber.func_78792_a(this.shape29);
      this.setRotateAngle(this.shape29, 0.1745F, 0.0F, 0.0F);
      this.addBox(this.shape29, 0, 6, -0.9922F, 0.0F, 0.0F, 1, 1, 1, 0.0F, false);
      this.addBox(this.shape29, 0, 6, -1.0078F, 0.0F, 0.0F, 1, 1, 1, 0.0F, false);
      this.shape18 = new ModelRenderer(this);
      this.shape18.func_78793_a(1.0F, -2.05F, -0.8F);
      this.root.func_78792_a(this.shape18);
      this.setRotateAngle(this.shape18, -0.4363F, 0.0F, 0.0F);
      this.addBox(this.shape18, 31, 19, -0.1F, 0.0F, 0.3F, 0, 0, 0, 0.0F, false);
      this.shape9 = new ModelRenderer(this);
      this.shape9.func_78793_a(-0.5F, 1.0F, 0.5F);
      this.shape18.func_78792_a(this.shape9);
      this.setRotateAngle(this.shape9, 0.4189F, 0.0F, 0.0F);
      this.addBox(this.shape9, 0, 12, -1.0F, 0.0F, -2.0F, 1, 2, 2, 0.0F, false);
      this.shape9_1 = new ModelRenderer(this);
      this.shape9_1.func_78793_a(-0.5F, 2.0F, 0.0F);
      this.shape18.func_78792_a(this.shape9_1);
      this.setRotateAngle(this.shape9_1, 0.1745F, 0.0F, 0.0F);
      this.addBox(this.shape9_1, 0, 0, -1.0F, 0.0F, 0.0F, 1, 1, 0, 0.0F, false);
      this.shape19 = new ModelRenderer(this);
      this.shape19.func_78793_a(-2.02F, 1.7F, 0.3F);
      this.shape18.func_78792_a(this.shape19);
      this.setRotateAngle(this.shape19, 0.6109F, 0.0F, 0.0F);
      this.addBox(this.shape19, 0, 26, 0.0F, 0.0F, 0.0F, 2, 4, 2, 0.0F, true);
      this.shape19_1 = new ModelRenderer(this);
      this.shape19_1.func_78793_a(0.02F, 1.5F, 2.0F);
      this.shape19.func_78792_a(this.shape19_1);
      this.setRotateAngle(this.shape19_1, 0.1745F, 0.0F, 0.0F);
      this.addBox(this.shape19_1, 16, 29, 0.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F, true);
      this.shape19_2 = new ModelRenderer(this);
      this.shape19_2.func_78793_a(-0.03F, 2.0F, 0.0F);
      this.shape19_1.func_78792_a(this.shape19_2);
      this.setRotateAngle(this.shape19_2, -0.3491F, 0.0F, 0.0F);
      this.addBox(this.shape19_2, 8, 29, 0.0F, 0.0F, -2.0F, 2, 1, 2, 0.0F, true);
      this.shape19_3 = new ModelRenderer(this);
      this.shape19_3.func_78793_a(-0.01F, 0.0F, -2.4F);
      this.shape19_2.func_78792_a(this.shape19_3);
      this.addBox(this.shape19_3, 8, 27, 0.0F, -0.01F, 0.0F, 2, 1, 1, 0.0F, true);
      this.shape19_4 = new ModelRenderer(this);
      this.shape19_4.func_78793_a(0.02F, 1.7F, 0.3F);
      this.shape18.func_78792_a(this.shape19_4);
      this.setRotateAngle(this.shape19_4, 0.6109F, 0.0F, 0.0F);
      this.addBox(this.shape19_4, 0, 26, -2.0F, 0.0F, 0.0F, 2, 4, 2, 0.0F, false);
      this.shape19_5 = new ModelRenderer(this);
      this.shape19_5.func_78793_a(-0.02F, 1.5F, 2.0F);
      this.shape19_4.func_78792_a(this.shape19_5);
      this.setRotateAngle(this.shape19_5, 0.1745F, 0.0F, 0.0F);
      this.addBox(this.shape19_5, 16, 29, -2.0F, 0.0F, -1.0F, 2, 2, 1, 0.0F, false);
      this.shape19_6 = new ModelRenderer(this);
      this.shape19_6.func_78793_a(0.03F, 2.0F, 0.0F);
      this.shape19_5.func_78792_a(this.shape19_6);
      this.setRotateAngle(this.shape19_6, -0.3491F, 0.0F, 0.0F);
      this.addBox(this.shape19_6, 8, 29, -2.0F, 0.0F, -2.0F, 2, 1, 2, 0.0F, false);
      this.shape19_7 = new ModelRenderer(this);
      this.shape19_7.func_78793_a(0.01F, 0.0F, -2.4F);
      this.shape19_6.func_78792_a(this.shape19_7);
      this.addBox(this.shape19_7, 8, 27, -2.0F, -0.01F, 0.0F, 2, 1, 1, 0.0F, false);
   }

   public void render(float flash, float scale) {
      float x = MathHelper.func_76126_a((float)(Math.PI * flash * flash));
      this.chamber.field_78798_e = -0.7F + x * 2.0F;
      this.hammer.field_78795_f = -0.5236F - x * 2.0F;
      this.root.func_78785_a(scale);
   }

   protected void addBox(
      ModelRenderer renderer, int texX, int texY, float offsetX, float offsetY, float offsetZ, int sizeX, int sizeY, int sizeZ, float inflate, boolean mirror
   ) {
      renderer.field_78809_i = mirror;
      renderer.field_78804_l.add(new ModelBox(renderer, texX, texY, offsetX, offsetY, offsetZ, sizeX, sizeY, sizeZ, inflate));
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
