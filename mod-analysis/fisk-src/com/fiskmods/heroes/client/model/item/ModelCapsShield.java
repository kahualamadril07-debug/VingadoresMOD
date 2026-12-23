package com.fiskmods.heroes.client.model.item;

import com.fiskmods.heroes.client.model.shape.ShapeRenderer;
import com.fiskmods.heroes.util.Vectors;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class ModelCapsShield extends ModelBase {
   public ShapeRenderer shape;
   public ShapeRenderer straps;
   public ModelRenderer strapWrist;
   public ModelRenderer strapGrip;

   public ModelCapsShield() {
      this.field_78090_t = 32;
      this.field_78089_u = 32;
      this.shape = new ShapeRenderer(this);
      float cScale = 0.9F;
      float scale = 0.33749998F;
      float length = 0.88593745F;
      float offsetY = -0.4F;
      float res = 0.59259266F;
      float thickness = 0.033749998F;
      float angle = 72.0F;
      int corners = 48;
      int curves = 6;
      Vec3 vec0 = Vec3.func_72443_a(0.33749998F, -0.4F - thickness, 0.0);
      this.shape.startBuilding(4);
      float minU = 4.0F;
      float minV = 16.0F;

      for (int i = 0; i < 5; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(
            Vec3.func_72443_a(0.88593745F, vec0.field_72448_b + thickness / 4.0F * 3.0F, 0.0), Math.toRadians(angle * i - 90.0F)
         );
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i - 0.5F) - 90.0F));
         Vec3 vec32 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 0.5F) - 90.0F));
         this.shape.addVertex(vec31, vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(Vec3.func_72443_a(0.0, vec0.field_72448_b, 0.0), minU, minV + 0.5F);
         this.shape.addVertex(vec32, vec32.field_72450_a * res * 8.0 + minU, -vec32.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.build();
         this.shape.addVertex(vec30, vec30.field_72450_a * res * 8.0 + minU, -vec30.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31, vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec32, vec32.field_72450_a * res * 8.0 + minU, -vec32.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.build();
      }

      this.shape.startBuildingQuads();

      for (int i = 0; i < 5; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(
            Vec3.func_72443_a(0.88593745F, vec0.field_72448_b + thickness / 4.0F * 3.0F, 0.0), Math.toRadians(angle * i - 90.0F)
         );
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i - 0.5F) - 90.0F));
         Vec3 vec32 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 0.5F) - 90.0F));
         Vec3 vec33 = vec30.func_72441_c(0.0, thickness / 2.0F, 0.0);
         this.shape.addVertex(vec33, vec33.field_72450_a * res * 8.0 + minU, -vec33.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31.func_72441_c(0.0, thickness, 0.0), vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec31, vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec30, vec30.field_72450_a * res * 8.0 + minU, -vec30.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.build();
         this.shape.addVertex(vec32, vec32.field_72450_a * res * 8.0 + minU, -vec32.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec32.func_72441_c(0.0, thickness, 0.0), vec32.field_72450_a * res * 8.0 + minU, -vec32.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec33, vec33.field_72450_a * res * 8.0 + minU, -vec33.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.addVertex(vec30, vec30.field_72450_a * res * 8.0 + minU, -vec30.field_72449_c * res * 8.0 + minV + 0.5);
         this.shape.build();
      }

      vec0 = Vec3.func_72443_a(0.9F, -0.4F, 0.0);
      angle = 7.5F;
      thickness = 0.5F;
      res = 0.5F;
      float f = thickness / 2.0F;
      this.shape.startBuilding(4);

      for (int i = 0; i < 48; i++) {
         Vec3 vec30 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * i - 90.0F));
         Vec3 vec31 = Vectors.rotateAroundY(vec0, Math.toRadians(angle * (i + 1) - 90.0F));
         minU = 12.0F;
         minV = 16.0F;
         this.shape.addVertex(vec30, vec30.field_72450_a * res * 8.0 + minU, -vec30.field_72449_c * res * 8.0 + minV);
         this.shape.addVertex(0.0F, -0.4F, 0.0F, minU, minV);
         this.shape.addVertex(vec31, vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV);
         this.shape.build();
         minU = 20.0F;
         this.shape.addVertex(vec30.func_72441_c(0.0, f, 0.0), -vec30.field_72450_a * res * 8.0 + minU, -vec30.field_72449_c * res * 8.0 + minV);
         this.shape.addVertex(vec31.func_72441_c(0.0, f, 0.0), -vec31.field_72450_a * res * 8.0 + minU, -vec31.field_72449_c * res * 8.0 + minV);
         this.shape.addVertex(Vec3.func_72443_a(0.0, -0.4F + f, 0.0), minU, minV);
         this.shape.build();
      }

      this.shape.startBuildingQuads();
      float texW = 24.0F;
      float texH = 6.0F;

      for (int i = 0; i < 48; i++) {
         double a0 = Math.toRadians(angle * i - 90.0F);
         double a1 = Math.toRadians(angle * (i + 1) - 90.0F);
         Vec3 vec30 = Vectors.rotateAroundY(vec0.func_72441_c(0.0, f, 0.0), a0);
         Vec3 vec31 = Vectors.rotateAroundY(vec0.func_72441_c(0.0, f, 0.0), a1);
         float u0 = texW * i / 48.0F;
         float u1 = texW * (i + 1) / 48.0F;
         float texY = 1.0F;
         minU = 0.0F;
         minV = 6.0F;

         for (int j = 1; j <= 6; j++) {
            float f1 = j / 6.0F;
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            texY -= (j + 1) / 6.0F - f1;
            Vec3 var61 = Vec3.func_72443_a(0.9F + Math.sin(f1) * 1.5 / 0.9F, -0.4F + f1 * f + f, 0.0);
            vec31 = Vectors.rotateAroundY(var61, a1);
            vec30 = Vectors.rotateAroundY(var61, a0);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.mirrorFace().build();
         }

         vec30 = Vectors.rotateAroundY(vec0, a0);
         vec31 = Vectors.rotateAroundY(vec0, a1);
         texY = 1.0F;
         minV = 0.0F;
         minU = 0.0F;

         for (int j = 1; j <= 6; j++) {
            float f1 = j / 6.0F;
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            texY -= (j + 1) / 6.0F - f1;
            Vec3 var63 = Vec3.func_72443_a(0.9F + Math.sin(f1) * 1.5 / 0.9F, -0.4F + f1 * thickness, 0.0);
            vec31 = Vectors.rotateAroundY(var63, a1);
            vec30 = Vectors.rotateAroundY(var63, a0);
            this.shape.addVertex(vec31, minU + u1, minV + texY * texH);
            this.shape.addVertex(vec30, minU + u0, minV + texY * texH);
            this.shape.build();
         }
      }

      this.straps = new ShapeRenderer(this);
      this.straps.startBuildingQuads();
      float edg = 7.0F;
      float w = 4.5F;
      float indent = 0.1396F;
      float yOff = 0.3F;
      minU = 0.0F;
      minV = 20.5F;
      float maxU = 1.0F;
      float maxV = minV + w;

      for (int i = 0; i < 2; i++) {
         for (int j = 0; j < 2; j++) {
            float rot = (float)Math.toRadians(90 + (j * 2 - 1) * 40 + i * 180);
            float x = edg * MathHelper.func_76126_a(rot);
            float y = edg * MathHelper.func_76134_b(rot);
            rot += (float) (Math.PI / 2);
            this.straps
               .addVertex(Vectors.rotateAroundY(Vectors.rotateAroundZ(Vec3.func_72443_a(w, 0.0, -0.5), indent), rot).func_72441_c(x, yOff, y), minU, minV);
            this.straps.addVertex(Vectors.rotateAroundY(Vec3.func_72443_a(0.0, 0.0, -0.5), rot).func_72441_c(x, yOff, y), minU, maxV);
            this.straps.addVertex(Vectors.rotateAroundY(Vec3.func_72443_a(0.0, 0.0, 0.5), rot).func_72441_c(x, yOff, y), maxU, maxV);
            this.straps
               .addVertex(Vectors.rotateAroundY(Vectors.rotateAroundZ(Vec3.func_72443_a(w, 0.0, 0.5), indent), rot).func_72441_c(x, yOff, y), maxU, minV);
         }
      }

      float x = -2.625F;
      yOff = -0.37F;
      minU = 1.0F;
      maxU = 5.0F;
      minV = 20.0F;
      maxV = 21.0F;
      w = 2.0F;
      this.straps.addVertex(x, yOff, w, minU, minV);
      this.straps.addVertex(x + 1.0F, yOff, w, minU, maxV);
      this.straps.addVertex(x + 1.0F, yOff, -w, maxU, maxV);
      this.straps.addVertex(x, yOff, -w, maxU, minV);
      x = -x - 1.0F;
      this.straps.addVertex(x, yOff, w, minU, minV);
      this.straps.addVertex(x + 1.0F, yOff, w, minU, maxV);
      this.straps.addVertex(x + 1.0F, yOff, -w, maxU, maxV);
      this.straps.addVertex(x, yOff, -w, maxU, minV);
      this.straps.build();
      this.strapWrist = new ModelRenderer(this, 12, 20);
      this.strapWrist.func_78790_a(-0.5F, 0.0F, -2.5F, 1, 3, 5, 0.0F);
      this.strapWrist.func_78793_a(x + 0.55F, -0.5F, 0.0F);
      this.strapWrist.field_78808_h = 0.0873F;
      this.strapGrip = new ModelRenderer(this, 0, 20);
      this.strapGrip.func_78790_a(-0.5F, 0.0F, -2.5F, 1, 5, 5, 0.0F);
      this.strapGrip.func_78793_a(-x - 0.55F, -0.5F, 0.0F);
      this.strapGrip.field_78808_h = -0.1396F;
   }

   public void render(int strapFlag) {
      boolean flag = GL11.glGetBoolean(2884);
      float scale = 3.0874999F;
      GL11.glPushMatrix();
      GL11.glScalef(scale, scale, scale);
      GL11.glEnable(2884);
      this.shape.render(0.0625F);
      GL11.glPopMatrix();
      this.straps.render(0.0625F);
      if (!flag) {
         GL11.glDisable(2884);
      }

      if (strapFlag == 1) {
         this.strapWrist.func_78785_a(0.0625F);
         this.strapGrip.func_78785_a(0.0625F);
      }
   }
}
