package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.GL11;

public class ModelSwordSheath extends ModelBase {
   public ModelRenderer main;
   public ModelRenderer rightSheath1;
   public ModelRenderer leftSheath1;
   public ModelRenderer rightSheath2;
   public ModelRenderer leftSheath2;

   public ModelSwordSheath() {
      this.textureWidth = 64;
      this.textureHeight = 64;
      this.leftSheath1 = new ModelRenderer(this, 0, 0);
      this.leftSheath1.setRotationPoint(1.0F, 4.0F, 2.5F);
      this.leftSheath1.addBox(-0.9F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.setRotateAngle(this.leftSheath1, 0.0F, 0.0F, (float) (Math.PI / 6));
      this.rightSheath1 = new ModelRenderer(this, 0, 0);
      this.rightSheath1.setRotationPoint(-1.0F, 4.0F, 2.5F);
      this.rightSheath1.addBox(-0.9F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.setRotateAngle(this.rightSheath1, 0.0F, 0.0F, (float) (-Math.PI / 6));
      this.main = new ModelRenderer(this, 6, 0);
      this.main.setRotationPoint(0.0F, 4.0F, 2.0F);
      this.main.addBox(-1.5F, -2.0F, 0.0F, 3, 4, 1, 0.0F);
      this.rightSheath2 = new ModelRenderer(this, 0, 0);
      this.rightSheath2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.rightSheath2.addBox(-1.1F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.leftSheath2 = new ModelRenderer(this, 0, 0);
      this.leftSheath2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.leftSheath2.addBox(-1.1F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.rightSheath1.addChild(this.rightSheath2);
      this.leftSheath1.addChild(this.leftSheath2);
   }

   public void render(float scale) {
      this.main.render(scale);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.rightSheath1.offsetX, this.rightSheath1.offsetY, this.rightSheath1.offsetZ);
      GL11.glTranslatef(this.rightSheath1.rotationPointX * scale, this.rightSheath1.rotationPointY * scale, this.rightSheath1.rotationPointZ * scale);
      GL11.glScaled(0.6, 0.6, 0.6);
      GL11.glTranslatef(-this.rightSheath1.offsetX, -this.rightSheath1.offsetY, -this.rightSheath1.offsetZ);
      GL11.glTranslatef(-this.rightSheath1.rotationPointX * scale, -this.rightSheath1.rotationPointY * scale, -this.rightSheath1.rotationPointZ * scale);
      this.rightSheath1.render(scale);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.leftSheath1.offsetX, this.leftSheath1.offsetY, this.leftSheath1.offsetZ);
      GL11.glTranslatef(this.leftSheath1.rotationPointX * scale, this.leftSheath1.rotationPointY * scale, this.leftSheath1.rotationPointZ * scale);
      GL11.glScaled(0.6, 0.6, 0.6);
      GL11.glTranslatef(-this.leftSheath1.offsetX, -this.leftSheath1.offsetY, -this.leftSheath1.offsetZ);
      GL11.glTranslatef(-this.leftSheath1.rotationPointX * scale, -this.leftSheath1.rotationPointY * scale, -this.leftSheath1.rotationPointZ * scale);
      this.leftSheath1.render(scale);
      GL11.glPopMatrix();
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
