package com.fiskmods.heroes.client.model.entity;

import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.util.FiskMath;
import com.fiskmods.heroes.util.SHRenderHelper;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;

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
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.shellL = new ModelRenderer(this, 0, 22);
      this.shellL.func_78793_a(2.4F, -2.3F, -1.6F);
      this.shellL.func_78790_a(-2.5F, -1.0F, 0.0F, 3, 3, 7, 0.0F);
      this.setRotateAngle(this.shellL, 0.08726646F, (float) (Math.PI / 180.0), 0.08726646F);
      this.legL2 = new ModelRenderer(this, 13, 14);
      this.legL2.field_78809_i = true;
      this.legL2.func_78793_a(2.0F, -0.5F, -0.5F);
      this.legL2.func_78790_a(-1.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legL2, 0.0F, (float) (-Math.PI * 2.0 / 9.0), 0.4537856F);
      this.wingL1 = new ModelRenderer(this, -5, 4);
      this.wingL1.field_78809_i = true;
      this.wingL1.func_78793_a(1.9F, -2.5F, -1.3F);
      this.wingL1.func_78790_a(-3.0F, -0.5F, 0.0F, 4, 0, 5, 0.0F);
      this.setRotateAngle(this.wingL1, 0.08726646F, 0.0F, 0.08726646F);
      this.shellR = new ModelRenderer(this, 0, 12);
      this.shellR.func_78793_a(-2.4F, -2.3F, -1.6F);
      this.shellR.func_78790_a(-0.5F, -1.0F, 0.0F, 3, 3, 7, 0.0F);
      this.setRotateAngle(this.shellR, 0.08726646F, (float) (-Math.PI / 180.0), -0.08726646F);
      this.wingL2 = new ModelRenderer(this, -4, 0);
      this.wingL2.field_78809_i = true;
      this.wingL2.func_78793_a(1.0F, -0.5F, 5.0F);
      this.wingL2.func_78790_a(-4.0F, 0.0F, 0.0F, 4, 0, 4, 0.0F);
      this.setRotateAngle(this.wingL2, 0.0F, (float) (-Math.PI * 5.0 / 12.0), (float) (-Math.PI / 180.0));
      this.wingR1 = new ModelRenderer(this, -5, 4);
      this.wingR1.func_78793_a(-1.9F, -2.5F, -1.3F);
      this.wingR1.func_78790_a(-1.0F, -0.5F, 0.0F, 4, 0, 5, 0.0F);
      this.setRotateAngle(this.wingR1, 0.08726646F, 0.0F, -0.08726646F);
      this.legR3 = new ModelRenderer(this, 13, 14);
      this.legR3.func_78793_a(-1.5F, -0.5F, -2.0F);
      this.legR3.func_78790_a(-5.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legR3, 0.0F, -0.87266463F, (float) (-Math.PI / 6));
      this.head = new ModelRenderer(this, 19, 0);
      this.head.func_78793_a(0.0F, -1.5F, -4.0F);
      this.head.func_78790_a(-1.5F, -1.0F, -1.5F, 3, 2, 2, 0.0F);
      this.legL3 = new ModelRenderer(this, 13, 14);
      this.legL3.field_78809_i = true;
      this.legL3.func_78793_a(1.5F, -0.5F, -2.0F);
      this.legL3.func_78790_a(-1.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legL3, 0.0F, 0.87266463F, (float) (Math.PI / 6));
      this.wingR2 = new ModelRenderer(this, -4, 0);
      this.wingR2.func_78793_a(-1.0F, -0.5F, 5.0F);
      this.wingR2.func_78790_a(0.0F, 0.0F, 0.0F, 4, 0, 4, 0.0F);
      this.setRotateAngle(this.wingR2, 0.0F, (float) (Math.PI * 5.0 / 12.0), (float) (Math.PI / 180.0));
      this.legR1 = new ModelRenderer(this, 13, 12);
      this.legR1.func_78793_a(-1.5F, -0.5F, 2.0F);
      this.legR1.func_78790_a(-6.0F, -0.5F, -0.5F, 7, 1, 1, 0.0F);
      this.setRotateAngle(this.legR1, 0.0F, 1.134464F, -0.6632251F);
      this.body = new ModelRenderer(this, 0, 0);
      this.body.func_78793_a(0.0F, 22.5F, 0.0F);
      this.body.func_78790_a(-2.5F, -3.0F, -4.0F, 5, 3, 9, 0.0F);
      this.legL1 = new ModelRenderer(this, 13, 12);
      this.legL1.field_78809_i = true;
      this.legL1.func_78793_a(1.5F, -0.5F, 2.0F);
      this.legL1.func_78790_a(-1.0F, -0.5F, -0.5F, 7, 1, 1, 0.0F);
      this.setRotateAngle(this.legL1, 0.0F, -1.134464F, 0.6632251F);
      this.legR2 = new ModelRenderer(this, 13, 14);
      this.legR2.func_78793_a(-2.0F, -0.5F, -0.5F);
      this.legR2.func_78790_a(-5.0F, -0.5F, -0.5F, 6, 1, 1, 0.0F);
      this.setRotateAngle(this.legR2, 0.0F, (float) (Math.PI * 2.0 / 9.0), -0.4537856F);
      this.horn = new ModelRenderer(this, 19, 0);
      this.horn.func_78793_a(0.0F, 0.5F, -1.5F);
      this.horn.func_78790_a(0.0F, -5.0F, -2.0F, 0, 5, 4, 0.0F);
      this.body.func_78792_a(this.shellL);
      this.body.func_78792_a(this.legL2);
      this.body.func_78792_a(this.wingL1);
      this.body.func_78792_a(this.shellR);
      this.wingL1.func_78792_a(this.wingL2);
      this.body.func_78792_a(this.wingR1);
      this.body.func_78792_a(this.legR3);
      this.body.func_78792_a(this.head);
      this.body.func_78792_a(this.legL3);
      this.wingR1.func_78792_a(this.wingR2);
      this.body.func_78792_a(this.legR1);
      this.body.func_78792_a(this.legL1);
      this.body.func_78792_a(this.legR2);
      this.head.func_78792_a(this.horn);
   }

   public void func_78088_a(Entity entity, float f, float f1, float f2, float f3, float f4, float f5) {
      this.func_78087_a(f, f1, f2, f3, f4, f5, entity);
      this.body.func_78785_a(f5);
   }

   public void setRotationAngles(float f, float f1, float f2, float f3, float f4, float f5, EntityCreetle entity) {
      float t = SHRenderHelper.interpolate(entity.flightTimer, entity.prevFlightTimer);
      t = FiskMath.curve(t);
      float bob = MathHelper.func_76134_b(f2 * 0.15F) * t;
      this.body.field_78797_d = 22.5F + MathHelper.func_76126_a(f2 * 0.15F) * t;
      this.body.field_78795_f = bob * 0.05F;
      this.head.field_78796_g = f3 / (180.0F / (float)Math.PI);
      this.head.field_78795_f = f4 / (180.0F / (float)Math.PI);
      f *= 2.0F;
      float f9 = -(MathHelper.func_76134_b(f * 0.6662F * 2.0F + 0.0F) * 0.4F + 0.2F) * f1;
      float f10 = -(MathHelper.func_76134_b(f * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 4.0)) * 0.4F + 0.2F) * f1;
      float f11 = -(MathHelper.func_76134_b(f * 0.6662F * 2.0F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F + 0.2F) * f1;
      float f13 = Math.abs(MathHelper.func_76126_a(f * 0.6662F + 0.0F) * 0.4F) * f1;
      float f14 = Math.abs(MathHelper.func_76126_a(f * 0.6662F + (float) (Math.PI * 3.0 / 4.0)) * 0.4F) * f1;
      float f15 = Math.abs(MathHelper.func_76126_a(f * 0.6662F + (float) (Math.PI * 3.0 / 2.0)) * 0.4F) * f1;
      this.setRotateAngle(this.legR1, 0.0F, 1.134464F + f9, -0.6632251F + f13);
      this.setRotateAngle(this.legR2, 0.0F, (float) (Math.PI * 2.0 / 9.0) + f10, -0.4537856F + f14);
      this.setRotateAngle(this.legR3, 0.0F, -0.87266463F + f11, (float) (-Math.PI / 6) + f15);
      this.setRotateAngle(this.legL1, 0.0F, -1.134464F - f9, 0.6632251F - f13);
      this.setRotateAngle(this.legL2, 0.0F, (float) (-Math.PI * 2.0 / 9.0) - f10, 0.4537856F - f14);
      this.setRotateAngle(this.legL3, 0.0F, 0.87266463F - f11, (float) (Math.PI / 6) - f15);
      if (t > 0.0F) {
         bob = MathHelper.func_76134_b(f2 * 0.15F + 2.0F) * t;
         f9 = 1.0F - 0.9F * t;
         f10 = (0.15F + f1) * t + bob * 0.1F;
         f11 = 0.9F * t;
         this.legR1.field_78796_g *= f9;
         this.legR2.field_78796_g *= f9;
         this.legR3.field_78796_g *= f9;
         this.legL1.field_78796_g *= f9;
         this.legL2.field_78796_g *= f9;
         this.legL3.field_78796_g *= f9;
         this.legR1.field_78796_g += f10;
         this.legR2.field_78796_g += f10;
         this.legR3.field_78796_g += f10;
         this.legR1.field_78808_h -= f11;
         this.legR2.field_78808_h -= f11;
         this.legR3.field_78808_h -= f11;
         this.legL1.field_78796_g -= f10;
         this.legL2.field_78796_g -= f10;
         this.legL3.field_78796_g -= f10;
         this.legL1.field_78808_h += f11;
         this.legL2.field_78808_h += f11;
         this.legL3.field_78808_h += f11;
      }

      f9 = 1.3F * t + bob * 0.1F;
      f10 = 0.2F * t;
      f11 = 1.0F * t;
      this.setRotateAngle(this.shellR, 0.08726646F + f9, (float) (-Math.PI / 180.0) - f10, -0.08726646F - f11);
      this.setRotateAngle(this.shellL, 0.08726646F + f9, (float) (Math.PI / 180.0) + f10, 0.08726646F + f11);
      t *= t * t;
      f2 *= 3.0F;
      f9 = (MathHelper.func_76134_b(f2) * 0.4F + 0.6F) * t;
      f10 = (MathHelper.func_76126_a(f2) * 0.6F + 0.2F) * t;
      f11 = (-MathHelper.func_76126_a(f2 + 1.0F) * 0.3F + 0.3F) * t;
      this.wingR2.field_78796_g = (float) (Math.PI * 5.0 / 12.0) * (1.0F - t);
      this.wingL2.field_78796_g = (float) (-Math.PI * 5.0 / 12.0) * (1.0F - t);
      this.wingR2.field_78800_c = -1.0F - t;
      this.wingL2.field_78800_c = 1.0F + t;
      this.setRotateAngle(this.wingR1, 0.08726646F + f9, -f10, -0.08726646F - f11);
      this.setRotateAngle(this.wingL1, 0.08726646F + f9, f10, 0.08726646F + f11);
      if (entity.func_70694_bm() != null) {
         this.setRotateAngle(this.legR3, -0.5F - this.head.field_78795_f * 0.7F, -1.6F + this.head.field_78795_f, -1.1F + this.head.field_78795_f / 2.0F);
      }
   }

   public void func_78087_a(float f, float f1, float f2, float f3, float f4, float f5, Entity entity) {
      this.setRotationAngles(f, f1, f2, f3, f4, f5, (EntityCreetle)entity);
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
