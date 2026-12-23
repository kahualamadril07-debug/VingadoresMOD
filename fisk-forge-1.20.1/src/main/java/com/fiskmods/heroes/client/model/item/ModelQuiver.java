package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;

public class ModelQuiver extends ModelBase {
   public static final ModelQuiver INSTANCE = new ModelQuiver();
   public final ModelRenderer body;
   public final ModelRenderer rightArm;
   public final ModelRenderer leftArm;
   public final ModelRenderer quiver;

   public ModelQuiver() {
      float scale = 0.05F;
      float scaleL2 = scale + 0.5F;
      float scaleL3 = scale / 2.0F + 0.5F;
      float f = 0.01F;
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.body = new ModelRenderer(this);
      this.body.cubeList.add(new ModelBox(this.body, 16, 16, -4.0F, 0.0F, -2.0F, 8, 12, 4, scale + f));
      this.body.cubeList.add(new ModelBox(this.body, 16, 32, -4.0F, 0.0F, -2.0F, 8, 12, 4, scaleL2 + f));
      this.rightArm = new ModelRenderer(this);
      this.rightArm.cubeList.add(new ModelBox(this.rightArm, 40, 16, -3.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F + f));
      this.rightArm.cubeList.add(new ModelBox(this.rightArm, 40, 32, -3.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3 + f));
      this.rightArm.setRotationPoint(-5.0F, 2.0F, 0.0F);
      this.leftArm = new ModelRenderer(this);
      this.leftArm.cubeList.add(new ModelBox(this.leftArm, 32, 48, -1.0F, -2.0F, -2.0F, 4, 12, 4, scale / 2.0F + f));
      this.leftArm.cubeList.add(new ModelBox(this.leftArm, 48, 48, -1.0F, -2.0F, -2.0F, 4, 12, 4, scaleL3 + f));
      this.leftArm.setRotationPoint(5.0F, 2.0F, 0.0F);
      this.quiver = new ModelRenderer(this);
      this.quiver.setRotationPoint(-3.75F, 0.0F, 3.51F);
      this.quiver.rotateAngleZ = -0.523599F;
      this.quiver.cubeList.add(new ModelBox(this.quiver, 0, 0, -2.0F, 0.5F, -1.5F, 4, 11, 3, 0.0F));
      this.body.addChild(this.quiver);
   }

   public void render() {
      this.body.render(0.0625F);
      this.rightArm.render(0.0625F);
      this.leftArm.render(0.0625F);
   }
}
