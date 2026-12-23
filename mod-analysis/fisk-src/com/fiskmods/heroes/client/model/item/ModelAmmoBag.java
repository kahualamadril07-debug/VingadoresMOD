package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;

public class ModelAmmoBag extends ModelBase {
   public static final ModelAmmoBag INSTANCE = new ModelAmmoBag();
   private final ModelRenderer bag;
   private final ModelRenderer bone;
   private final ModelRenderer cube_r1;
   private final ModelRenderer cube_r2;
   private final ModelRenderer cube_r3;
   private final ModelRenderer cube_r4;
   private final ModelRenderer cube_r5;
   private final ModelRenderer cube_r6;
   private final ModelRenderer cube_r7;
   private final ModelRenderer cube_r8;
   private final ModelRenderer cube_r9;

   private ModelAmmoBag() {
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.bag = new ModelRenderer(this);
      this.bag.func_78793_a(0.0F, 24.0F, 0.0F);
      this.bone = new ModelRenderer(this);
      this.bone.func_78793_a(0.957F, -18.168F, 4.0F);
      this.bag.func_78792_a(this.bone);
      this.setRotationAngle(this.bone, 0.0F, 0.0F, -1.0472F);
      this.bone.field_78804_l.add(new ModelBox(this.bone, 0, 14, -2.0F, -3.0F, -7.5F, 5, 3, 2, 0.0F));
      this.cube_r1 = new ModelRenderer(this);
      this.cube_r1.func_78793_a(-4.7375F, -4.4579F, -0.5446F);
      this.bone.func_78792_a(this.cube_r1);
      this.setRotationAngle(this.cube_r1, 0.0F, 0.0F, 0.2662F);
      this.cube_r1.field_78804_l.add(new ModelBox(this.cube_r1, 0, 9, 2.1142F, -1.1123F, -1.7578F, 1, 1, 1, 0.0F));
      this.cube_r2 = new ModelRenderer(this);
      this.cube_r2.func_78793_a(-4.1983F, -4.3141F, -0.5446F);
      this.bone.func_78792_a(this.cube_r2);
      this.setRotationAngle(this.cube_r2, 0.0F, 0.0F, 0.2662F);
      this.cube_r2.field_78804_l.add(new ModelBox(this.cube_r2, 0, 4, 2.1142F, -1.1123F, -1.7578F, 8, 1, 1, 0.0F));
      this.cube_r3 = new ModelRenderer(this);
      this.cube_r3.func_78793_a(-3.8013F, -3.0469F, -0.5446F);
      this.bone.func_78792_a(this.cube_r3);
      this.setRotationAngle(this.cube_r3, 0.0F, 0.0F, 0.2662F);
      this.cube_r3.field_78804_l.add(new ModelBox(this.cube_r3, 0, 0, 0.1142F, -1.2412F, -1.7578F, 10, 1, 1, 0.0F));
      this.cube_r3.field_78804_l.add(new ModelBox(this.cube_r3, 0, 2, 0.1142F, -1.1123F, -1.7578F, 10, 1, 1, 0.0F));
      this.cube_r4 = new ModelRenderer(this);
      this.cube_r4.func_78793_a(6.8523F, -0.9948F, 0.7054F);
      this.bone.func_78792_a(this.cube_r4);
      this.setRotationAngle(this.cube_r4, 0.0F, 0.0F, -0.5236F);
      this.cube_r4.field_78804_l.add(new ModelBox(this.cube_r4, 0, 6, -1.0F, -2.0F, -3.0F, 1, 2, 1, 0.0F));
      this.cube_r5 = new ModelRenderer(this);
      this.cube_r5.func_78793_a(-2.9288F, -3.5355F, -5.2946F);
      this.bone.func_78792_a(this.cube_r5);
      this.setRotationAngle(this.cube_r5, 0.0F, 0.0F, -0.5105F);
      this.cube_r5.field_78804_l.add(new ModelBox(this.cube_r5, 0, 12, -0.8398F, -1.0F, 3.0F, 2, 1, 1, 0.0F));
      this.cube_r6 = new ModelRenderer(this);
      this.cube_r6.func_78793_a(-2.9353F, -3.5469F, -5.5446F);
      this.bone.func_78792_a(this.cube_r6);
      this.setRotationAngle(this.cube_r6, 0.0F, 0.0F, -0.5105F);
      this.cube_r6.field_78804_l.add(new ModelBox(this.cube_r6, 0, 6, -0.8398F, -1.0F, -1.0F, 2, 1, 5, 0.0F));
      this.cube_r7 = new ModelRenderer(this);
      this.cube_r7.func_78793_a(-1.25F, 0.0F, -7.0F);
      this.bone.func_78792_a(this.cube_r7);
      this.setRotationAngle(this.cube_r7, -0.0055F, 0.1141F, 0.8868F);
      this.cube_r7.field_78804_l.add(new ModelBox(this.cube_r7, 14, 14, -3.9725F, -2.1578F, 0.0023F, 4, 2, 1, 0.0F));
      this.cube_r8 = new ModelRenderer(this);
      this.cube_r8.func_78793_a(6.8452F, -1.0F, 0.3526F);
      this.bone.func_78792_a(this.cube_r8);
      this.setRotationAngle(this.cube_r8, 0.0F, 0.0F, -0.5236F);
      this.cube_r8.field_78804_l.add(new ModelBox(this.cube_r8, 9, 7, -1.0F, -2.0F, -7.0F, 1, 2, 5, 0.0F));
      this.cube_r9 = new ModelRenderer(this);
      this.cube_r9.func_78793_a(3.0F, -2.5F, -7.0F);
      this.bone.func_78792_a(this.cube_r9);
      this.setRotationAngle(this.cube_r9, 0.0F, -0.1178F, 0.0F);
      this.cube_r9.field_78804_l.add(new ModelBox(this.cube_r9, 16, 6, 0.0F, 0.0F, 0.0F, 3, 2, 1, 0.0F));
   }

   public void render() {
      this.bag.func_78785_a(0.0625F);
   }

   public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
