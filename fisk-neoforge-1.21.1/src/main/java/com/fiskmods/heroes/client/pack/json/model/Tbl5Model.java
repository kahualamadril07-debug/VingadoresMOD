// Port fiel do original 1.7.10 (Fase 6a) - modelo tbl v5 (dados Gson).
package com.fiskmods.heroes.client.pack.json.model;

import java.util.ArrayList;
import java.util.List;

public class Tbl5Model implements ITblModel {
   private int texWidth;
   private int texHeight;
   private List<Tbl5Part> parts = new ArrayList<>();

   public Tbl5Model() {
   }

   @Override
   public TblModelBase create() {
      return new TblModelBase(this.parts, this.texWidth, this.texHeight);
   }

   public Tbl5Model copy() {
      Tbl5Model m = new Tbl5Model();
      m.texWidth = this.texWidth;
      m.texHeight = this.texHeight;
      this.parts.forEach(t -> m.parts.add(t.copy()));
      return m;
   }

   public Tbl5Model inverted() {
      Tbl5Model m = this.copy();
      m.parts.forEach(Tbl5Part::invert);
      return m;
   }

   @Override
   public ITblModel inflated(float amount) {
      Tbl5Model m = this.copy();
      m.parts.forEach(t -> t.inflate(amount));
      return m;
   }
}
