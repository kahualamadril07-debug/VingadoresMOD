package com.fiskmods.heroes.client.model.item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class ModelSwordSheath extends ModelBase {
   public ModelRenderer main;
   public ModelRenderer rightSheath1;
   public ModelRenderer leftSheath1;
   public ModelRenderer rightSheath2;
   public ModelRenderer leftSheath2;

   public ModelSwordSheath() {
      this.field_78090_t = 64;
      this.field_78089_u = 64;
      this.leftSheath1 = new ModelRenderer(this, 0, 0);
      this.leftSheath1.func_78793_a(1.0F, 4.0F, 2.5F);
      this.leftSheath1.func_78790_a(-0.9F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.setRotateAngle(this.leftSheath1, 0.0F, 0.0F, (float) (Math.PI / 6));
      this.rightSheath1 = new ModelRenderer(this, 0, 0);
      this.rightSheath1.func_78793_a(-1.0F, 4.0F, 2.5F);
      this.rightSheath1.func_78790_a(-0.9F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.setRotateAngle(this.rightSheath1, 0.0F, 0.0F, (float) (-Math.PI / 6));
      this.main = new ModelRenderer(this, 6, 0);
      this.main.func_78793_a(0.0F, 4.0F, 2.0F);
      this.main.func_78790_a(-1.5F, -2.0F, 0.0F, 3, 4, 1, 0.0F);
      this.rightSheath2 = new ModelRenderer(this, 0, 0);
      this.rightSheath2.func_78793_a(0.0F, 0.0F, 0.0F);
      this.rightSheath2.func_78790_a(-1.1F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.leftSheath2 = new ModelRenderer(this, 0, 0);
      this.leftSheath2.func_78793_a(0.0F, 0.0F, 0.0F);
      this.leftSheath2.func_78790_a(-1.1F, -11.0F, -0.5F, 2, 36, 1, 0.0F);
      this.rightSheath1.func_78792_a(this.rightSheath2);
      this.leftSheath1.func_78792_a(this.leftSheath2);
   }

   public void render(float scale) {
      this.main.func_78785_a(scale);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.rightSheath1.field_82906_o, this.rightSheath1.field_82908_p, this.rightSheath1.field_82907_q);
      GL11.glTranslatef(this.rightSheath1.field_78800_c * scale, this.rightSheath1.field_78797_d * scale, this.rightSheath1.field_78798_e * scale);
      GL11.glScaled(0.6, 0.6, 0.6);
      GL11.glTranslatef(-this.rightSheath1.field_82906_o, -this.rightSheath1.field_82908_p, -this.rightSheath1.field_82907_q);
      GL11.glTranslatef(-this.rightSheath1.field_78800_c * scale, -this.rightSheath1.field_78797_d * scale, -this.rightSheath1.field_78798_e * scale);
      this.rightSheath1.func_78785_a(scale);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.leftSheath1.field_82906_o, this.leftSheath1.field_82908_p, this.leftSheath1.field_82907_q);
      GL11.glTranslatef(this.leftSheath1.field_78800_c * scale, this.leftSheath1.field_78797_d * scale, this.leftSheath1.field_78798_e * scale);
      GL11.glScaled(0.6, 0.6, 0.6);
      GL11.glTranslatef(-this.leftSheath1.field_82906_o, -this.leftSheath1.field_82908_p, -this.leftSheath1.field_82907_q);
      GL11.glTranslatef(-this.leftSheath1.field_78800_c * scale, -this.leftSheath1.field_78797_d * scale, -this.leftSheath1.field_78798_e * scale);
      this.leftSheath1.func_78785_a(scale);
      GL11.glPopMatrix();
   }

   public void setRotateAngle(ModelRenderer modelRenderer, float x, float y, float z) {
      modelRenderer.field_78795_f = x;
      modelRenderer.field_78796_g = y;
      modelRenderer.field_78808_h = z;
   }
}
