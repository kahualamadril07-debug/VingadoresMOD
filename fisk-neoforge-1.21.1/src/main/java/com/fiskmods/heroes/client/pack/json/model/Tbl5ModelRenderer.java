// Port fiel do original 1.7.10 (Fase 6a) - renderer de parte tbl v5.
package com.fiskmods.heroes.client.pack.json.model;

public class Tbl5ModelRenderer extends AbstractTblModelRenderer {
   public Tbl5ModelRenderer(TblModelBase model, Tbl5Part c) {
      super(model, c.name);
      this.mirror = c.mirror;
      this.textureOffsetX = c.texOffX;
      this.textureOffsetY = c.texOffY;
      this.rotationPointX = c.rotPX;
      this.rotationPointY = c.rotPY;
      this.rotationPointZ = c.rotPZ;
      this.rotateAngleX = (float)Math.toRadians(c.rotAX);
      this.rotateAngleY = (float)Math.toRadians(c.rotAY);
      this.rotateAngleZ = (float)Math.toRadians(c.rotAZ);

      // fiel: um TblModelCube por Tbl5Box (o Tbl5ModelBox do original)
      for (Tbl5Box box : c.boxes) {
         this.cubeList.add(
            new TblModelCube(
               c.texOffX + box.texOffX,
               c.texOffY + box.texOffY,
               box.posX,
               box.posY,
               box.posZ,
               box.dimX,
               box.dimY,
               box.dimZ,
               box.expandX,
               box.expandY,
               box.expandZ,
               c.mirror,
               this.textureWidth,
               this.textureHeight
            )
         );
      }

      this.setInitState();
   }
}
