package com.fiskmods.heroes.client.model;

import java.util.function.Consumer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import org.lwjgl.opengl.GL11;

public class EffectModelRenderer extends ModelRenderer {
   public static boolean renderEffects;
   private final Consumer<Float> render;

   public EffectModelRenderer(ModelBase model, int texOffX, int texOffY, Consumer<Float> consumer) {
      super(model, texOffX, texOffY);
      this.render = consumer;
   }

   public EffectModelRenderer(ModelBase model, int texOffX, int texOffY) {
      this(model, texOffX, texOffY, null);
   }

   public void func_78785_a(float scale) {
      if (renderEffects) {
         if (!this.field_78807_k && this.field_78806_j) {
            GL11.glTranslatef(this.field_82906_o, this.field_82908_p, this.field_82907_q);
            if (this.field_78795_f == 0.0F && this.field_78796_g == 0.0F && this.field_78808_h == 0.0F) {
               if (this.field_78800_c == 0.0F && this.field_78797_d == 0.0F && this.field_78798_e == 0.0F) {
                  if (this.render != null) {
                     this.render.accept(scale);
                  }

                  if (this.field_78805_m != null) {
                     for (int i = 0; i < this.field_78805_m.size(); i++) {
                        ((ModelRenderer)this.field_78805_m.get(i)).func_78785_a(scale);
                     }
                  }
               } else {
                  GL11.glTranslatef(this.field_78800_c * scale, this.field_78797_d * scale, this.field_78798_e * scale);
                  if (this.render != null) {
                     this.render.accept(scale);
                  }

                  if (this.field_78805_m != null) {
                     for (int i = 0; i < this.field_78805_m.size(); i++) {
                        ((ModelRenderer)this.field_78805_m.get(i)).func_78785_a(scale);
                     }
                  }

                  GL11.glTranslatef(-this.field_78800_c * scale, -this.field_78797_d * scale, -this.field_78798_e * scale);
               }
            } else {
               GL11.glPushMatrix();
               GL11.glTranslatef(this.field_78800_c * scale, this.field_78797_d * scale, this.field_78798_e * scale);
               if (this.field_78808_h != 0.0F) {
                  GL11.glRotatef(this.field_78808_h * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
               }

               if (this.field_78796_g != 0.0F) {
                  GL11.glRotatef(this.field_78796_g * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
               }

               if (this.field_78795_f != 0.0F) {
                  GL11.glRotatef(this.field_78795_f * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
               }

               if (this.render != null) {
                  this.render.accept(scale);
               }

               if (this.field_78805_m != null) {
                  for (int i = 0; i < this.field_78805_m.size(); i++) {
                     ((ModelRenderer)this.field_78805_m.get(i)).func_78785_a(scale);
                  }
               }

               GL11.glPopMatrix();
            }

            GL11.glTranslatef(-this.field_82906_o, -this.field_82908_p, -this.field_82907_q);
         }
      } else {
         super.func_78785_a(scale);
      }
   }
}
