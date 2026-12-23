package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;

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
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.bag = new ModelRenderer(this);
      this.bag.setRotationPoint(0.0F, 24.0F, 0.0F);
      this.bone = new ModelRenderer(this);
      this.bone.setRotationPoint(0.957F, -18.168F, 4.0F);
      this.bag.addChild(this.bone);
      this.setRotationAngle(this.bone, 0.0F, 0.0F, -1.0472F);
      this.bone.cubeList.add(new ModelBox(this.bone, 0, 14, -2.0F, -3.0F, -7.5F, 5, 3, 2, 0.0F));
      this.cube_r1 = new ModelRenderer(this);
      this.cube_r1.setRotationPoint(-4.7375F, -4.4579F, -0.5446F);
      this.bone.addChild(this.cube_r1);
      this.setRotationAngle(this.cube_r1, 0.0F, 0.0F, 0.2662F);
      this.cube_r1.cubeList.add(new ModelBox(this.cube_r1, 0, 9, 2.1142F, -1.1123F, -1.7578F, 1, 1, 1, 0.0F));
      this.cube_r2 = new ModelRenderer(this);
      this.cube_r2.setRotationPoint(-4.1983F, -4.3141F, -0.5446F);
      this.bone.addChild(this.cube_r2);
      this.setRotationAngle(this.cube_r2, 0.0F, 0.0F, 0.2662F);
      this.cube_r2.cubeList.add(new ModelBox(this.cube_r2, 0, 4, 2.1142F, -1.1123F, -1.7578F, 8, 1, 1, 0.0F));
      this.cube_r3 = new ModelRenderer(this);
      this.cube_r3.setRotationPoint(-3.8013F, -3.0469F, -0.5446F);
      this.bone.addChild(this.cube_r3);
      this.setRotationAngle(this.cube_r3, 0.0F, 0.0F, 0.2662F);
      this.cube_r3.cubeList.add(new ModelBox(this.cube_r3, 0, 0, 0.1142F, -1.2412F, -1.7578F, 10, 1, 1, 0.0F));
      this.cube_r3.cubeList.add(new ModelBox(this.cube_r3, 0, 2, 0.1142F, -1.1123F, -1.7578F, 10, 1, 1, 0.0F));
      this.cube_r4 = new ModelRenderer(this);
      this.cube_r4.setRotationPoint(6.8523F, -0.9948F, 0.7054F);
      this.bone.addChild(this.cube_r4);
      this.setRotationAngle(this.cube_r4, 0.0F, 0.0F, -0.5236F);
      this.cube_r4.cubeList.add(new ModelBox(this.cube_r4, 0, 6, -1.0F, -2.0F, -3.0F, 1, 2, 1, 0.0F));
      this.cube_r5 = new ModelRenderer(this);
      this.cube_r5.setRotationPoint(-2.9288F, -3.5355F, -5.2946F);
      this.bone.addChild(this.cube_r5);
      this.setRotationAngle(this.cube_r5, 0.0F, 0.0F, -0.5105F);
      this.cube_r5.cubeList.add(new ModelBox(this.cube_r5, 0, 12, -0.8398F, -1.0F, 3.0F, 2, 1, 1, 0.0F));
      this.cube_r6 = new ModelRenderer(this);
      this.cube_r6.setRotationPoint(-2.9353F, -3.5469F, -5.5446F);
      this.bone.addChild(this.cube_r6);
      this.setRotationAngle(this.cube_r6, 0.0F, 0.0F, -0.5105F);
      this.cube_r6.cubeList.add(new ModelBox(this.cube_r6, 0, 6, -0.8398F, -1.0F, -1.0F, 2, 1, 5, 0.0F));
      this.cube_r7 = new ModelRenderer(this);
      this.cube_r7.setRotationPoint(-1.25F, 0.0F, -7.0F);
      this.bone.addChild(this.cube_r7);
      this.setRotationAngle(this.cube_r7, -0.0055F, 0.1141F, 0.8868F);
      this.cube_r7.cubeList.add(new ModelBox(this.cube_r7, 14, 14, -3.9725F, -2.1578F, 0.0023F, 4, 2, 1, 0.0F));
      this.cube_r8 = new ModelRenderer(this);
      this.cube_r8.setRotationPoint(6.8452F, -1.0F, 0.3526F);
      this.bone.addChild(this.cube_r8);
      this.setRotationAngle(this.cube_r8, 0.0F, 0.0F, -0.5236F);
      this.cube_r8.cubeList.add(new ModelBox(this.cube_r8, 9, 7, -1.0F, -2.0F, -7.0F, 1, 2, 5, 0.0F));
      this.cube_r9 = new ModelRenderer(this);
      this.cube_r9.setRotationPoint(3.0F, -2.5F, -7.0F);
      this.bone.addChild(this.cube_r9);
      this.setRotationAngle(this.cube_r9, 0.0F, -0.1178F, 0.0F);
      this.cube_r9.cubeList.add(new ModelBox(this.cube_r9, 16, 6, 0.0F, 0.0F, 0.0F, 3, 2, 1, 0.0F));
   }

   public void render() {
      this.bag.render(0.0625F);
   }

   public void setRotationAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
