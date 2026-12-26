// Port fiel do original 1.7.10 (Fase 6a) - parte v5 de modelo tbl (dados Gson).
package com.fiskmods.heroes.client.pack.json.model;

import java.util.ArrayList;
import java.util.List;

public class Tbl5Part extends AbstractTblCube {
   String name;
   int texOffX;
   int texOffY;
   float rotPX;
   float rotPY;
   float rotPZ;
   float rotAX;
   float rotAY;
   float rotAZ;
   boolean mirror;
   private boolean showModel;
   List<Tbl5Box> boxes = new ArrayList<>();
   private List<Tbl5Part> children = new ArrayList<>();

   public Tbl5Part() {
   }

   @Override
   protected AbstractTblModelRenderer instantiate(TblModelBase model) {
      return new Tbl5ModelRenderer(model, this);
   }

   protected Tbl5Part copy() {
      Tbl5Part c = new Tbl5Part();
      c.name = this.name;
      c.texOffX = this.texOffX;
      c.texOffY = this.texOffY;
      c.rotPX = this.rotPX;
      c.rotPY = this.rotPY;
      c.rotPZ = this.rotPZ;
      c.rotAX = this.rotAX;
      c.rotAY = this.rotAY;
      c.rotAZ = this.rotAZ;
      c.mirror = this.mirror;
      c.showModel = this.showModel;
      this.boxes.forEach(t -> c.boxes.add(t.copy()));
      this.children.forEach(t -> c.children.add(t.copy()));
      return c;
   }

   @Override
   protected void invert() {
      this.rotPX *= -1.0F;
      this.rotAY *= -1.0F;
      this.rotAZ *= -1.0F;
      this.mirror = !this.mirror;
      this.boxes.forEach(Tbl5Box::invert);
      this.children.forEach(Tbl5Part::invert);
   }

   @Override
   protected void inflate(float amount) {
      this.boxes.forEach(t -> t.inflate(amount));
      this.children.forEach(t -> t.inflate(amount));
   }

   @Override
   protected boolean isHidden() {
      return !this.showModel;
   }

   @Override
   protected List<? extends AbstractTblCube> getChildren() {
      return this.children;
   }
}
