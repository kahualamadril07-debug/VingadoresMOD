package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.GL11;

public class ModelFlashRing extends ModelBase {
   public ModelRenderer ring1;
   public ModelRenderer upperRingSide1;
   public ModelRenderer upperRingSide2;
   public ModelRenderer topRing1;
   public ModelRenderer upperRingBase1;
   public ModelRenderer lightningBolt1;
   public ModelRenderer ring2;
   public ModelRenderer ring3;
   public ModelRenderer ring4;
   public ModelRenderer ring5;
   public ModelRenderer ring6;
   public ModelRenderer ring7;
   public ModelRenderer ring8;
   public ModelRenderer topRing2;
   public ModelRenderer topRing3;
   public ModelRenderer topRing4;
   public ModelRenderer topRing5;
   public ModelRenderer topRing6;
   public ModelRenderer topRing7;
   public ModelRenderer topRing8;
   public ModelRenderer upperRingBase2;
   public ModelRenderer lightningBolt2;
   public ModelRenderer lightningBolt3;

   public ModelFlashRing() {
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.lightningBolt2 = new ModelRenderer(this, 6, 15);
      this.lightningBolt2.setRotationPoint(0.0F, 0.0F, 0.8F);
      this.lightningBolt2.addBox(0.3F, -0.5F, -0.2F, 1, 1, 2, 0.0F);
      this.topRing7 = new ModelRenderer(this, 9, 0);
      this.topRing7.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing7.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing7, 0.0F, 0.0F, (float) (-Math.PI / 2));
      this.ring2 = new ModelRenderer(this, 0, 0);
      this.ring2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring2.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring2, 0.0F, 0.0F, (float) (Math.PI / 4));
      this.topRing5 = new ModelRenderer(this, 9, 0);
      this.topRing5.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing5.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing5, 0.0F, 0.0F, (float) Math.PI);
      this.topRing3 = new ModelRenderer(this, 9, 0);
      this.topRing3.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing3.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing3, 0.0F, 0.0F, (float) (Math.PI / 2));
      this.upperRingSide2 = new ModelRenderer(this, 0, 15);
      this.upperRingSide2.mirror = true;
      this.upperRingSide2.setRotationPoint(1.58F, -0.95F, 0.0F);
      this.upperRingSide2.addBox(-0.5F, 0.0F, -1.0F, 1, 3, 2, 0.0F);
      this.setRotateAngle(this.upperRingSide2, 0.0F, 0.0F, (float) (-Math.PI / 6));
      this.lightningBolt3 = new ModelRenderer(this, 6, 15);
      this.lightningBolt3.setRotationPoint(0.0F, 0.0F, -0.8F);
      this.lightningBolt3.addBox(-1.3F, -0.5F, -1.8F, 1, 1, 2, 0.0F);
      this.topRing4 = new ModelRenderer(this, 9, 0);
      this.topRing4.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing4.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing4, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 4.0));
      this.ring4 = new ModelRenderer(this, 0, 0);
      this.ring4.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring4.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring4, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 4.0));
      this.ring8 = new ModelRenderer(this, 0, 0);
      this.ring8.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring8.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring8, 0.0F, 0.0F, (float) (-Math.PI * 3.0 / 4.0));
      this.topRing6 = new ModelRenderer(this, 9, 0);
      this.topRing6.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing6.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing6, 0.0F, 0.0F, (float) (-Math.PI / 4));
      this.upperRingBase1 = new ModelRenderer(this, 0, 10);
      this.upperRingBase1.setRotationPoint(0.0F, -0.4F, 0.0F);
      this.upperRingBase1.addBox(-2.5F, -1.0F, -2.0F, 5, 1, 4, 0.0F);
      this.upperRingBase2 = new ModelRenderer(this, 0, 4);
      this.upperRingBase2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.upperRingBase2.addBox(-2.0F, -1.0F, -2.5F, 4, 1, 5, 0.0F);
      this.ring3 = new ModelRenderer(this, 0, 0);
      this.ring3.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring3.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring3, 0.0F, 0.0F, (float) (Math.PI / 2));
      this.topRing1 = new ModelRenderer(this, 9, 0);
      this.topRing1.setRotationPoint(0.0F, -0.7F, 0.0F);
      this.topRing1.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing1, (float) (Math.PI / 2), 0.0F, 0.0F);
      this.ring5 = new ModelRenderer(this, 0, 0);
      this.ring5.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring5.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring5, 0.0F, 0.0F, (float) Math.PI);
      this.topRing8 = new ModelRenderer(this, 9, 0);
      this.topRing8.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing8.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing8, 0.0F, 0.0F, (float) (-Math.PI * 3.0 / 4.0));
      this.ring7 = new ModelRenderer(this, 0, 0);
      this.ring7.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring7.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring7, 0.0F, 0.0F, (float) (-Math.PI / 2));
      this.ring1 = new ModelRenderer(this, 0, 0);
      this.ring1.setRotationPoint(0.0F, 3.0F, 0.0F);
      this.ring1.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.upperRingSide1 = new ModelRenderer(this, 0, 15);
      this.upperRingSide1.setRotationPoint(-1.58F, -0.95F, 0.0F);
      this.upperRingSide1.addBox(-0.5F, 0.0F, -1.0F, 1, 3, 2, 0.0F);
      this.setRotateAngle(this.upperRingSide1, 0.0F, 0.0F, (float) (Math.PI / 6));
      this.ring6 = new ModelRenderer(this, 0, 0);
      this.ring6.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.ring6.addBox(-1.5F, -3.65F, -1.5F, 3, 1, 3, 0.0F);
      this.setRotateAngle(this.ring6, 0.0F, 0.0F, (float) (-Math.PI / 4));
      this.topRing2 = new ModelRenderer(this, 9, 0);
      this.topRing2.setRotationPoint(0.0F, 0.0F, 0.0F);
      this.topRing2.addBox(-1.5F, -3.65F, -1.0F, 3, 1, 2, 0.0F);
      this.setRotateAngle(this.topRing2, 0.0F, 0.0F, (float) (Math.PI / 4));
      this.lightningBolt1 = new ModelRenderer(this, 6, 15);
      this.lightningBolt1.setRotationPoint(0.0F, -1.0F, 0.0F);
      this.lightningBolt1.addBox(-0.5F, -0.5F, -1.0F, 1, 1, 2, 0.0F);
      this.setRotateAngle(this.lightningBolt1, 0.0F, (float) (Math.PI / 6), 0.0F);
      this.lightningBolt1.addChild(this.lightningBolt2);
      this.topRing1.addChild(this.topRing7);
      this.ring1.addChild(this.ring2);
      this.topRing1.addChild(this.topRing5);
      this.topRing1.addChild(this.topRing3);
      this.lightningBolt1.addChild(this.lightningBolt3);
      this.topRing1.addChild(this.topRing4);
      this.ring1.addChild(this.ring4);
      this.ring1.addChild(this.ring8);
      this.topRing1.addChild(this.topRing6);
      this.upperRingBase1.addChild(this.upperRingBase2);
      this.ring1.addChild(this.ring3);
      this.ring1.addChild(this.ring5);
      this.topRing1.addChild(this.topRing8);
      this.ring1.addChild(this.ring7);
      this.ring1.addChild(this.ring6);
      this.topRing1.addChild(this.topRing2);
   }

   public void render() {
      GL11.glPushMatrix();
      GL11.glTranslatef(this.upperRingSide2.offsetX, this.upperRingSide2.offsetY, this.upperRingSide2.offsetZ);
      GL11.glTranslatef(this.upperRingSide2.rotationPointX * 0.0625F, this.upperRingSide2.rotationPointY * 0.0625F, this.upperRingSide2.rotationPointZ * 0.0625F);
      GL11.glScaled(1.0, 1.0, 0.8);
      GL11.glTranslatef(-this.upperRingSide2.offsetX, -this.upperRingSide2.offsetY, -this.upperRingSide2.offsetZ);
      GL11.glTranslatef(
         -this.upperRingSide2.rotationPointX * 0.0625F, -this.upperRingSide2.rotationPointY * 0.0625F, -this.upperRingSide2.rotationPointZ * 0.0625F
      );
      this.upperRingSide2.render(0.0625F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.upperRingBase1.offsetX, this.upperRingBase1.offsetY, this.upperRingBase1.offsetZ);
      GL11.glTranslatef(this.upperRingBase1.rotationPointX * 0.0625F, this.upperRingBase1.rotationPointY * 0.0625F, this.upperRingBase1.rotationPointZ * 0.0625F);
      GL11.glScaled(0.6, 0.55, 0.6);
      GL11.glTranslatef(-this.upperRingBase1.offsetX, -this.upperRingBase1.offsetY, -this.upperRingBase1.offsetZ);
      GL11.glTranslatef(
         -this.upperRingBase1.rotationPointX * 0.0625F, -this.upperRingBase1.rotationPointY * 0.0625F, -this.upperRingBase1.rotationPointZ * 0.0625F
      );
      this.upperRingBase1.render(0.0625F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.topRing1.offsetX, this.topRing1.offsetY, this.topRing1.offsetZ);
      GL11.glTranslatef(this.topRing1.rotationPointX * 0.0625F, this.topRing1.rotationPointY * 0.0625F, this.topRing1.rotationPointZ * 0.0625F);
      GL11.glScaled(0.55, 0.5, 0.55);
      GL11.glTranslatef(-this.topRing1.offsetX, -this.topRing1.offsetY, -this.topRing1.offsetZ);
      GL11.glTranslatef(-this.topRing1.rotationPointX * 0.0625F, -this.topRing1.rotationPointY * 0.0625F, -this.topRing1.rotationPointZ * 0.0625F);
      this.topRing1.render(0.0625F);
      GL11.glPopMatrix();
      this.ring1.render(0.0625F);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.upperRingSide1.offsetX, this.upperRingSide1.offsetY, this.upperRingSide1.offsetZ);
      GL11.glTranslatef(this.upperRingSide1.rotationPointX * 0.0625F, this.upperRingSide1.rotationPointY * 0.0625F, this.upperRingSide1.rotationPointZ * 0.0625F);
      GL11.glScaled(1.0, 1.0, 0.8);
      GL11.glTranslatef(-this.upperRingSide1.offsetX, -this.upperRingSide1.offsetY, -this.upperRingSide1.offsetZ);
      GL11.glTranslatef(
         -this.upperRingSide1.rotationPointX * 0.0625F, -this.upperRingSide1.rotationPointY * 0.0625F, -this.upperRingSide1.rotationPointZ * 0.0625F
      );
      this.upperRingSide1.render(0.0625F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.lightningBolt1.offsetX, this.lightningBolt1.offsetY, this.lightningBolt1.offsetZ);
      GL11.glTranslatef(this.lightningBolt1.rotationPointX * 0.0625F, this.lightningBolt1.rotationPointY * 0.0625F, this.lightningBolt1.rotationPointZ * 0.0625F);
      GL11.glScaled(0.4, 0.5, 0.9);
      GL11.glTranslatef(-this.lightningBolt1.offsetX, -this.lightningBolt1.offsetY, -this.lightningBolt1.offsetZ);
      GL11.glTranslatef(
         -this.lightningBolt1.rotationPointX * 0.0625F, -this.lightningBolt1.rotationPointY * 0.0625F, -this.lightningBolt1.rotationPointZ * 0.0625F
      );
      this.lightningBolt1.render(0.0625F);
      GL11.glPopMatrix();
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
