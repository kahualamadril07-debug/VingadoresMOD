// Port fiel do original 1.7.10 (Fase 6a) - cubo abstrato de modelo tbl.
package com.fiskmods.heroes.client.pack.json.model;

import java.util.List;
import java.util.Objects;

public abstract class AbstractTblCube {
   public AbstractTblCube() {
   }

   protected abstract AbstractTblModelRenderer instantiate(TblModelBase var1);

   protected abstract AbstractTblCube copy();

   protected abstract void invert();

   protected abstract void inflate(float var1);

   protected abstract boolean isHidden();

   protected abstract List<? extends AbstractTblCube> getChildren();

   // fiel: create() do original (func_78792_a vira addChild do port)
   public AbstractTblModelRenderer create(TblModelBase model) {
      if (this.isHidden()) {
         return null;
      }

      AbstractTblModelRenderer shape = this.instantiate(model);
      this.getChildren().stream().map(t -> t.create(model)).filter(Objects::nonNull).forEach(shape::addChild);
      return shape;
   }
}
