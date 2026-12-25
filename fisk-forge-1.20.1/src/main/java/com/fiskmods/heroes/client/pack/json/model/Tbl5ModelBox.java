package com.fiskmods.heroes.client.pack.json.model;

import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import com.fiskmods.heroes.client.compat.ModelBox;
import com.fiskmods.heroes.client.compat.ModelRenderer;
import com.fiskmods.heroes.client.compat.PositionTextureVertex;
import com.fiskmods.heroes.client.compat.TexturedQuad;
import com.fiskmods.heroes.client.compat.Tessellator;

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
      this.posX1 = posX;
      this.posY1 = posY;
      this.posZ1 = posZ;
      this.posX2 = posX + dimX;
      this.posY2 = posY + dimY;
      this.posZ2 = posZ + dimZ;
      this.vertexPositions = new PositionTextureVertex[8];
      this.quadList = new Tbl5TexturedQuad[6];
      float f = posX + dimX;
      float f1 = posY + dimY;
      float f2 = posZ + dimZ;
      posX -= expandX;
      posY -= expandY;
      posZ -= expandZ;
      f += expandX;
      f1 += expandY;
      f2 += expandZ;
      if (r.mirror) {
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
      this.vertexPositions[0] = v7;
      this.vertexPositions[1] = v;
      this.vertexPositions[2] = v1;
      this.vertexPositions[3] = v2;
      this.vertexPositions[4] = v3;
      this.vertexPositions[5] = v4;
      this.vertexPositions[6] = v5;
      this.vertexPositions[7] = v6;
      this.quadList[0] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v4, v, v1, v5},
         texOffX + dimZ + dimX,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimZ,
         texOffY + dimZ + dimY,
         r.textureWidth,
         r.textureHeight
      );
      this.quadList[1] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v7, v3, v6, v2}, texOffX, texOffY + dimZ, texOffX + dimZ, texOffY + dimZ + dimY, r.textureWidth, r.textureHeight
      );
      this.quadList[2] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v4, v3, v7, v}, texOffX + dimZ, texOffY, texOffX + dimZ + dimX, texOffY + dimZ, r.textureWidth, r.textureHeight
      );
      this.quadList[3] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v1, v2, v6, v5},
         texOffX + dimZ + dimX,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimX,
         texOffY,
         r.textureWidth,
         r.textureHeight
      );
      this.quadList[4] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v, v7, v2, v1},
         texOffX + dimZ,
         texOffY + dimZ,
         texOffX + dimZ + dimX,
         texOffY + dimZ + dimY,
         r.textureWidth,
         r.textureHeight
      );
      this.quadList[5] = new Tbl5TexturedQuad(
         new PositionTextureVertex[]{v3, v4, v5, v6},
         texOffX + dimZ + dimX + dimZ,
         texOffY + dimZ,
         texOffX + dimZ + dimX + dimZ + dimX,
         texOffY + dimZ + dimY,
         r.textureWidth,
         r.textureHeight
      );
      if (r.mirror) {
         for (TexturedQuad element : this.quadList) {
            element.flipFace();
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public void render(Tessellator tessellator, float scale) {
      for (TexturedQuad element : this.quadList) {
         element.draw(tessellator, scale);
      }
   }
}
