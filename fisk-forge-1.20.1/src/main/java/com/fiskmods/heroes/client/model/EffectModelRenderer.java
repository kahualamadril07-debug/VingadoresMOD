package com.fiskmods.heroes.client.model;

import java.util.function.Consumer;
import com.fiskmods.heroes.client.compat.ModelBase;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.GL11;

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

   public void render(float scale) {
      if (renderEffects) {
         if (!this.isHidden && this.showModel) {
            GL11.glTranslatef(this.offsetX, this.offsetY, this.offsetZ);
            if (this.rotateAngleX == 0.0F && this.rotateAngleY == 0.0F && this.rotateAngleZ == 0.0F) {
               if (this.rotationPointX == 0.0F && this.rotationPointY == 0.0F && this.rotationPointZ == 0.0F) {
                  if (this.render != null) {
                     this.render.accept(scale);
                  }

                  if (this.childModels != null) {
                     for (int i = 0; i < this.childModels.size(); i++) {
                        ((ModelRenderer)this.childModels.get(i)).render(scale);
                     }
                  }
               } else {
                  GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
                  if (this.render != null) {
                     this.render.accept(scale);
                  }

                  if (this.childModels != null) {
                     for (int i = 0; i < this.childModels.size(); i++) {
                        ((ModelRenderer)this.childModels.get(i)).render(scale);
                     }
                  }

                  GL11.glTranslatef(-this.rotationPointX * scale, -this.rotationPointY * scale, -this.rotationPointZ * scale);
               }
            } else {
               GL11.glPushMatrix();
               GL11.glTranslatef(this.rotationPointX * scale, this.rotationPointY * scale, this.rotationPointZ * scale);
               if (this.rotateAngleZ != 0.0F) {
                  GL11.glRotatef(this.rotateAngleZ * (180.0F / (float)Math.PI), 0.0F, 0.0F, 1.0F);
               }

               if (this.rotateAngleY != 0.0F) {
                  GL11.glRotatef(this.rotateAngleY * (180.0F / (float)Math.PI), 0.0F, 1.0F, 0.0F);
               }

               if (this.rotateAngleX != 0.0F) {
                  GL11.glRotatef(this.rotateAngleX * (180.0F / (float)Math.PI), 1.0F, 0.0F, 0.0F);
               }

               if (this.render != null) {
                  this.render.accept(scale);
               }

               if (this.childModels != null) {
                  for (int i = 0; i < this.childModels.size(); i++) {
                     ((ModelRenderer)this.childModels.get(i)).render(scale);
                  }
               }

               GL11.glPopMatrix();
            }

            GL11.glTranslatef(-this.offsetX, -this.offsetY, -this.offsetZ);
         }
      } else {
         super.render(scale);
      }
   }
}
