package com.fiskmods.heroes.client.pack.json.model;

public class Tbl5ModelRenderer extends AbstractTblModelRenderer {
   public Tbl5ModelRenderer(TblModelBase model, Tbl5Part c) {
      super(model, c.name);
      this.mirror = c.mirror;
      this.setTextureOffset(c.texOffX, c.texOffY);
      this.setRotationPoint(c.rotPX, c.rotPY, c.rotPZ);
      this.rotateAngleX = (float)Math.toRadians(c.rotAX);
      this.rotateAngleY = (float)Math.toRadians(c.rotAY);
      this.rotateAngleZ = (float)Math.toRadians(c.rotAZ);

      for (Tbl5Box box : c.boxes) {
         this.cubeList
            .add(
               new Tbl5ModelBox(
                  this,
                  c.texOffX + box.texOffX,
                  c.texOffY + box.texOffY,
                  box.getX(),
                  box.getY(),
                  box.getZ(),
                  box.dimX,
                  box.dimY,
                  box.dimZ,
                  box.expandX,
                  box.expandY,
                  box.expandZ
               )
            );
      }

      this.setInitState();
   }
}
