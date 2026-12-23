package com.fiskmods.heroes.client.pack.json.model;

public class Tbl5ModelRenderer extends AbstractTblModelRenderer {
   public Tbl5ModelRenderer(TblModelBase model, Tbl5Part c) {
      super(model, c.name);
      this.field_78809_i = c.mirror;
      this.func_78784_a(c.texOffX, c.texOffY);
      this.func_78793_a(c.rotPX, c.rotPY, c.rotPZ);
      this.field_78795_f = (float)Math.toRadians(c.rotAX);
      this.field_78796_g = (float)Math.toRadians(c.rotAY);
      this.field_78808_h = (float)Math.toRadians(c.rotAZ);

      for (Tbl5Box box : c.boxes) {
         this.field_78804_l
            .add(
               new Tbl5ModelBox(
                  this,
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
                  box.expandZ
               )
            );
      }

      this.setInitState();
   }
}
