package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.GL11;

public class ModelBoStaff extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;

   public ModelBoStaff() {
      this.textureWidth = 16;
      this.textureHeight = 16;
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.shape1.addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
      this.shape2 = new ModelRenderer(this, 4, 0);
      this.shape2.setRotationPoint(0.0F, 8.0F, 0.0F);
      this.shape2.addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
      this.shape3 = new ModelRenderer(this, 8, 0);
      this.shape3.setRotationPoint(0.0F, 16.0F, 0.0F);
      this.shape3.addBox(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
   }

   public void render(float f) {
      this.shape2.rotationPointY = FiskMath.lerp(0.5F, 8.0F, f);
      this.shape3.rotationPointY = FiskMath.lerp(1.0F, 16.0F, f);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.shape2.offsetX, this.shape2.offsetY, this.shape2.offsetZ);
      GL11.glTranslatef(this.shape2.rotationPointX * 0.0625F, this.shape2.rotationPointY * 0.0625F, this.shape2.rotationPointZ * 0.0625F);
      GL11.glScaled(0.85, 1.0, 0.85);
      GL11.glTranslatef(-this.shape2.offsetX, -this.shape2.offsetY, -this.shape2.offsetZ);
      GL11.glTranslatef(-this.shape2.rotationPointX * 0.0625F, -this.shape2.rotationPointY * 0.0625F, -this.shape2.rotationPointZ * 0.0625F);
      this.shape2.render(0.0625F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.shape3.offsetX, this.shape3.offsetY, this.shape3.offsetZ);
      GL11.glTranslatef(this.shape3.rotationPointX * 0.0625F, this.shape3.rotationPointY * 0.0625F, this.shape3.rotationPointZ * 0.0625F);
      GL11.glScaled(0.7, 1.0, 0.7);
      GL11.glTranslatef(-this.shape3.offsetX, -this.shape3.offsetY, -this.shape3.offsetZ);
      GL11.glTranslatef(-this.shape3.rotationPointX * 0.0625F, -this.shape3.rotationPointY * 0.0625F, -this.shape3.rotationPointZ * 0.0625F);
      this.shape3.render(0.0625F);
      GL11.glPopMatrix();
      this.shape1.render(0.0625F);
   }
}
