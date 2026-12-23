package com.fiskmods.heroes.client.model.entity;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.Mth;

public class ModelCreetle extends ModelBase {
   public ModelRenderer body;
   public ModelRenderer head;
   public ModelRenderer horn;
   public ModelRenderer legL1;
   public ModelRenderer legL2;
   public ModelRenderer legL3;
   public ModelRenderer legR1;
   public ModelRenderer legR2;
   public ModelRenderer legR3;
   public ModelRenderer shellL;
   public ModelRenderer shellR;
   public ModelRenderer wingL1;
   public ModelRenderer wingL2;
   public ModelRenderer wingR1;
   public ModelRenderer wingR2;

   public ModelCreetle() {
      this.textureWidth = 32;
      this.textureHeight = 32;
      this.shellL = new ModelRenderer(this, 0, 22);
      this.shellL.setRotationPoint(2.4F, -2.3F, -1.6F);
      this.shellL.addBox(-2.5F, -1.0F, 0.0F, 3, 3, 7, 0.0F);
      this.setRotateAngle(this.shellL, 0.08726646F, (float) (Math.PI / 180.0), 0.08726646F);
      this.legL2 = new ModelRenderer(this, 13, 14);
      this.legL2.mirror = true;
      this.legL2.setRotationPoint(2.0F, -0.5F, -0.5F);
      this.legL2.addBox(-1.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legL2, 0.0F, (float) (-Math.PI * 2.0 / 9.0), 0.4537856F);
      this.wingL1 = new ModelRenderer(this, -5, 4);
      this.wingL1.mirror = true;
      this.wingL1.setRotationPoint(1.9F, -2.5F, -1.3F);
      this.wingL1.addBox(-3.0F, -0.5F, 0.0F, 4, 0, 5, 0.0F);
      this.setRotateAngle(this.wingL1, 0.08726646F, 0.0F, 0.08726646F);
      this.shellR = new ModelRenderer(this, 0, 12);
      this.shellR.setRotationPoint(-2.4F, -2.3F, -1.6F);
      this.shellR.addBox(-0.5F, -1.0F, 0.0F, 3, 3, 7, 0.0F);
      this.setRotateAngle(this.shellR, 0.08726646F, (float) (-Math.PI / 180.0), -0.08726646F);
      this.wingL2 = new ModelRenderer(this, -4, 0);
      this.wingL2.mirror = true;
      this.wingL2.setRotationPoint(1.0F, -0.5F, 5.0F);
      this.wingL2.addBox(-4.0F, 0.0F, 0.0F, 4, 0, 4, 0.0F);
      this.setRotateAngle(this.wingL2, 0.0F, (float) (-Math.PI * 5.0 / 12.0), (float) (-Math.PI / 180.0));
      this.wingR1 = new ModelRenderer(this, -5, 4);
      this.wingR1.setRotationPoint(-1.9F, -2.5F, -1.3F);
      this.wingR1.addBox(-1.0F, -0.5F, 0.0F, 4, 0, 5, 0.0F);
      this.setRotateAngle(this.wingR1, 0.08726646F, 0.0F, -0.08726646F);
      this.legR3 = new ModelRenderer(this, 13, 14);
      this.legR3.setRotationPoint(-1.5F, -0.5F, -2.0F);
      this.legR3.addBox(-5.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legR3, 0.0F, -0.87266463F, (float) (-Math.PI / 6));
      this.head = new ModelRenderer(this, 19, 0);
      this.head.setRotationPoint(0.0F, -1.5F, -4.0F);
      this.head.addBox(-1.5F, -1.0F, -1.5F, 3, 2, 2, 0.0F);
      this.legL3 = new ModelRenderer(this, 13, 14);
      this.legL3.mirror = true;
      this.legL3.setRotationPoint(1.5F, -0.5F, -2.0F);
      this.legL3.addBox(-1.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legL3, 0.0F, 0.87266463F, (float) (Math.PI / 6));
      this.wingR2 = new ModelRenderer(this, -4, 0);
      this.wingR2.setRotationPoint(-1.0F, -0.5F, 5.0F);
      this.wingR2.addBox(0.0F, 0.0F, 0.0F, 4, 0, 4, 0.0F);
      this.setRotateAngle(this.wingR2, 0.0F, (float) (Math.PI * 5.0 / 12.0), (float) (Math.PI / 180.0));
      this.legR1 = new ModelRenderer(this, 13, 12);
      this.legR1.setRotationPoint(-1.5F, -0.5F, 2.0F);
      this.legR1.addBox(-6.0F, -0.5F, -0.5F, 7, 1, 1, 0.0F);
      this.setRotateAngle(this.legR1, 0.0F, 1.134464F, -0.6632251F);
      this.body = new ModelRenderer(this, 0, 0);
      this.body.setRotationPoint(0.0F, 22.5F, 0.0F);
      this.body.addBox(-2.5F, -3.0F, -4.0F, 5, 3, 9, 0.0F);
      this.legL1 = new ModelRenderer(this, 13, 12);
      this.legL1.mirror = true;
      this.legL1.setRotationPoint(1.5F, -0.5F, 2.0F);
      this.legL1.addBox(-1.0F, -0.5F, -0.5F, 7, 1, 1, 0.0F);
      this.setRotateAngle(this.legL1, 0.0F, -1.134464F, 0.6632251F);
      this.legR2 = new ModelRenderer(this, 13, 14);
      this.legR2.setRotationPoint(-2.0F, -0.5F, -0.5F);
      this.legR2.addBox(-5.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legR2, 0.0F, (float) (Math.PI * 2.0 / 9.0), -0.4537856F);
      this.horn = new ModelRenderer(this, 19, 0);
      this.horn.setRotationPoint(0.0F, 0.5F, -1.5F);
      this.horn.addBox(0.0F, -5.0F, -2.0F, 0, 5, 4, 0.0F);
      this.body.addChild(this.shellL);
      this.body.addChild(this.legL2);
      this.body.addChild(this.wingL1);
      this.body.addChild(this.shellR);
      this.wingL1.addChild(this.wingL2);
      this.body.addChild(this.wingR1);
      this.body.addChild(this.legR3);
      this.body.addChild(this.head);
      this.body.addChild(this.legL3);
      this.wingR1.addChild(this.wingR2);
      this.body.addChild(this.legR1);
      this.body.addChild(this.legL1);
      this.body.addChild(this.legR2);
      this.head.addChild(this.horn);
   }

   public void render(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.setRotationAngles(f, f1, f2, f3, f4, f5, entity);
      this.body.render(f5);
   }

   public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, EntityCreetle entity) {
      float t = SHRenderHelper.interpolate(entity.flightTimer, entity.prevFlightTimer);
      t = FiskMath.curve(t);
      float bob = Mth.cos(f2 * 0.15F) * t;
      this.body.rotationPointY = 22.5F + Mth.sin(f2 * 0.15F) * t;
      this.body.rotateAngleX = bob * 0.05F;
      this.head.rotateAngleY = f3 / (180.0F / (float)Math.PI);
      this.head.rotateAngleX = f4 / (180.0F / (float)Math.PI);
      f *= 2.0F;
      float f9 = -(Mth.cos(f * 0.6662F * 2.0F + 0.0F) * 0.4F + 0.2F) * f1;
      float f10 = -(Mth.cos(f * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 4.0)) * 0.4F + 0.2F) * f1;
      float f11 = -(Mth.cos(f * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F + 0.2F) * f1;
      float f13 = Math.abs(Mth.sin(f * 0.6662F + 0.0F) * 0.4F) * f1;
      float f14 = Math.abs(Mth.sin(f * 0.6662F + (float) (Math.PI * 3.0 / 4.0)) * 0.4F) * f1;
      float f15 = Math.abs(Mth.sin(f * 0.6662F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * f1;
      this.setRotateAngle(this.legR1, 0.0F, 1.134464F + f9, -0.6632251F + f13);
      this.setRotateAngle(this.legR2, 0.0F, (float) (Math.PI * 2.0 / 9.0) + f10, -0.4537856F + f14);
      this.setRotateAngle(this.legR3, 0.0F, -0.87266463F + f11, (float) (-Math.PI / 6) + f15);
      this.setRotateAngle(this.legL1, 0.0F, -1.134464F - f9, 0.6632251F - f13);
      this.setRotateAngle(this.legL2, 0.0F, (float) (-Math.PI * 2.0 / 9.0) - f10, 0.4537856F - f14);
      this.setRotateAngle(this.legL3, 0.0F, 0.87266463F - f11, (float) (Math.PI / 6) - f15);
      if (t > 0.0F) {
         bob = Mth.cos(f2 * 0.15F + 2.0F) * t;
         f9 = 1.0F - 0.9F * t;
         f10 = (0.15F + f1) * t + bob * 0.1F;
         f11 = 0.9F * t;
         this.legR1.rotateAngleY *= f9;
         this.legR2.rotateAngleY *= f9;
         this.legR3.rotateAngleY *= f9;
         this.legL1.rotateAngleY *= f9;
         this.legL2.rotateAngleY *= f9;
         this.legL3.rotateAngleY *= f9;
         this.legR1.rotateAngleY += f10;
         this.legR2.rotateAngleY += f10;
         this.legR3.rotateAngleY += f10;
         this.legR1.rotateAngleZ -= f11;
         this.legR2.rotateAngleZ -= f11;
         this.legR3.rotateAngleZ -= f11;
         this.legL1.rotateAngleY -= f10;
         this.legL2.rotateAngleY -= f10;
         this.legL3.rotateAngleY -= f10;
         this.legL1.rotateAngleZ += f11;
         this.legL2.rotateAngleZ += f11;
         this.legL3.rotateAngleZ += f11;
      }

      f9 = 1.3F * t + bob * 0.1F;
      f10 = 0.2F * t;
      f11 = 1.0F * t;
      this.setRotateAngle(this.shellR, 0.08726646F + f9, (float) (-Math.PI / 180.0) - f10, -0.08726646F - f11);
      this.setRotateAngle(this.shellL, 0.08726646F + f9, (float) (Math.PI / 180.0) + f10, 0.08726646F + f11);
      t *= t * t;
      f2 *= 3.0F;
      f9 = (Mth.cos(f2) * 0.4F + 0.6F) * t;
      f10 = (Mth.sin(f2) * 0.6F + 0.2F) * t;
      f11 = (-Mth.sin(f2 + 1.0F) * 0.3F + 0.3F) * t;
      this.wingR2.rotateAngleY = (float) (Math.PI * 5.0 / 12.0) * (1.0F - t);
      this.wingL2.rotateAngleY = (float) (-Math.PI * 5.0 / 12.0) * (1.0F - t);
      this.wingR2.rotationPointX = -1.0F - t;
      this.wingL2.rotationPointX = 1.0F + t;
      this.setRotateAngle(this.wingR1, 0.08726646F + f9, -f10, -0.08726646F - f11);
      this.setRotateAngle(this.wingL1, 0.08726646F + f9, f10, 0.08726646F + f11);
      if (entity.getMainHandItem() != null) {
         this.setRotateAngle(this.legR3, -0.5F - this.head.rotateAngleX * 0.7F, -1.6F + this.head.rotateAngleX, -1.1F + this.head.rotateAngleX / 2.0F);
      }
   }

   public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
      this.setRotationAngles(f, f1, f2, f3, f4, f5, (EntityCreetle)entity);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.rotateAngleX = x;
      modelRenderer.rotateAngleY = y;
      modelRenderer.rotateAngleZ = z;
   }
}
