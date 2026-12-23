package com.fiskmods.heroes.client.pack.json.model;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.PositionTextureVertex;
import net.minecraft.client.model.TexturedQuad;
import net.minecraft.client.renderer.Tessellator;

public class Tbl5ModelBox extends ModelBox {
   public Tbl5ModelBox(
      ModelRenderer r,
      int texOffX,
      int texOffY,
      float posX,
      float posY,
      float posZ,
      float dimX,
      float dimY,
      float dimZ,
      float expandX,
      float expandY,
      float expandZ
   ) {
      super(r, 0, 0, 0.0F, 0.0F, 0.0F, 0, 0, 0, 0.0F);
      this.field_78252_a = posX;
      this.field_78250_b = posY;
      this.field_78251_c = posZ;
      this.field_78248_d = posX + dimX;
      this.field_78249_e = posY + dimY;
      this.field_78246_f = posZ + dimZ;
      this.field_78253_h = new PositionTextureVertex[8];
      this.field_78254_i = new Tbl5TexturedQuad[6];
      float f = posX + dimX;
      float f1 = posY + dimY;
      float f2 = posZ + dimZ;
      posX -= expandX;
      posY -= expandY;
      posZ -= expandZ;
      f += expandX;
      f1 += expandY;
      f2 += expandZ;
      if (r.field_78809_i) {
         float f7 = f;
         f = posX;
         posX = f7;
      }

      PositionTextureVertex v7 = new PositionTextureVertex(posX, posY, posZ, 0.0F, 0.0F);
      PositionTextureVertex v = new PositionTextureVertex(f, posY, posZ, 0.0F, 8.0F);
      PositionTextureVertex v1 = new PositionTextureVertex(f, f1, posZ, 8.0F, 8.0F);
      PositionTextureVertex v2 = new PositionTextureVertex(posX, f1, posZ, 8.0F, 0.0F);
      PositionTextureVertex v3 = new PositionTextureVertex(posX, posY, f2, 0.0F, 0.0F);
      PositionTextureVertex v4 = new PositionTextureVertex(f, posY, f2, 0.0F, 8.0F);
      PositionTextureVertex v5 = new PositionTextureVertex(f, f1, f2, 8.0F, 8.0F);
      PositionTextureVertex v6 = new PositionTextureVertex(posX, f1, f2, 8.0F, 0.0F);
      this.field_78253_h[0] = v7;
      this.field_78253_h[1] = v;
      this.field_78253_h[2] = v1;
      this.field_78253_h[3] = v2;
      this.field_78253_h[4] = v3;
      this.field_78253_h[5] = v4;
      this.field_78253_h[6] = v5;
      this.field_78253_h[7] = v6;
      this.field_78254_i[0] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v4, v, v1, v5},
         texOffX + dimZ + dimX,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimZ,
         texOffY + dimZ + dimY,
         r.field_78801_a,
         r.field_78799_b
      );
      this.field_78254_i[1] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v7, v3, v6, v2}, texOffX, texOffY + dimZ, texOffX + dimZ, texOffY + dimZ + dimY, r.field_78801_a, r.field_78799_b
      );
      this.field_78254_i[2] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v4, v3, v7, v}, texOffX + dimZ, texOffY, texOffX + dimZ + dimX, texOffY + dimZ, r.field_78801_a, r.field_78799_b
      );
      this.field_78254_i[3] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v1, v2, v6, v5},
         texOffX + dimZ + dimX,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimX,
         texOffY,
         r.field_78801_a,
         r.field_78799_b
      );
      this.field_78254_i[4] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v, v7, v2, v1},
         texOffX + dimZ,
         texOffY + dimZ,
         texOffX + dimZ + dimX,
         texOffY + dimZ + dimY,
         r.field_78801_a,
         r.field_78799_b
      );
      this.field_78254_i[5] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v3, v4, v5, v6},
         texOffX + dimZ + dimX + dimZ,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimZ + dimX,
         texOffY + dimZ + dimY,
         r.field_78801_a,
         r.field_78799_b
      );
      if (r.field_78809_i) {
         for (TexturedQuad element : this.field_78254_i) {
            element.func_78235_a();
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void func_78245_a(Tessellator tessellator, float scale) {
      for (TexturedQuad element : this.field_78254_i) {
         element.func_78236_a(tessellator, scale);
      }
   }
}
