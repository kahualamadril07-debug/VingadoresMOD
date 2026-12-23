package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.util.FiskMath;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class ModelBoStaff extends ModelBase {
   public ModelRenderer shape1;
   public ModelRenderer shape2;
   public ModelRenderer shape3;

   public ModelBoStaff() {
      this.field_78090_t = 16;
      this.field_78089_u = 16;
      this.shape1 = new ModelRenderer(this, 0, 0);
      this.shape1.func_78793_a(0.0F, 0.0F, 0.0F);
      this.shape1.func_78790_a(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
      this.shape2 = new ModelRenderer(this, 4, 0);
      this.shape2.func_78793_a(0.0F, 8.0F, 0.0F);
      this.shape2.func_78790_a(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
      this.shape3 = new ModelRenderer(this, 8, 0);
      this.shape3.func_78793_a(0.0F, 16.0F, 0.0F);
      this.shape3.func_78790_a(-0.5F, 0.0F, -0.5F, 1, 8, 1, 0.0F);
   }

   public void render(float f) {
      this.shape2.field_78797_d = FiskMath.lerp(0.5F, 8.0F, f);
      this.shape3.field_78797_d = FiskMath.lerp(1.0F, 16.0F, f);
      GL11.glPushMatrix();
      GL11.glTranslatef(this.shape2.field_82906_o, this.shape2.field_82908_p, this.shape2.field_82907_q);
      GL11.glTranslatef(this.shape2.field_78800_c * 0.0625F, this.shape2.field_78797_d * 0.0625F, this.shape2.field_78798_e * 0.0625F);
      GL11.glScaled(0.85, 1.0, 0.85);
      GL11.glTranslatef(-this.shape2.field_82906_o, -this.shape2.field_82908_p, -this.shape2.field_82907_q);
      GL11.glTranslatef(-this.shape2.field_78800_c * 0.0625F, -this.shape2.field_78797_d * 0.0625F, -this.shape2.field_78798_e * 0.0625F);
      this.shape2.func_78785_a(0.0625F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslatef(this.shape3.field_82906_o, this.shape3.field_82908_p, this.shape3.field_82907_q);
      GL11.glTranslatef(this.shape3.field_78800_c * 0.0625F, this.shape3.field_78797_d * 0.0625F, this.shape3.field_78798_e * 0.0625F);
      GL11.glScaled(0.7, 1.0, 0.7);
      GL11.glTranslatef(-this.shape3.field_82906_o, -this.shape3.field_82908_p, -this.shape3.field_82907_q);
      GL11.glTranslatef(-this.shape3.field_78800_c * 0.0625F, -this.shape3.field_78797_d * 0.0625F, -this.shape3.field_78798_e * 0.0625F);
      this.shape3.func_78785_a(0.0625F);
      GL11.glPopMatrix();
      this.shape1.func_78785_a(0.0625F);
   }
}
