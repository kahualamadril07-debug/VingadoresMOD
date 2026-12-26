// Port fiel do original 1.7.10 (Fase 6a) - modelo tbl v2-4 (dados Gson).
package com.fiskmods.heroes.client.pack.json.model;

import java.util.ArrayList;
import java.util.List;

public class TblModel implements ITblModel {
   private int textureWidth;
   private int textureHeight;
   private List<TblCube> cubes = new ArrayList<>();

   public TblModel() {
   }

   @Override
   public TblModelBase create() {
      return new TblModelBase(this.cubes, this.textureWidth, this.textureHeight);
   }

   public TblModel copy() {
      TblModel m = new TblModel();
      m.textureWidth = this.textureWidth;
      m.textureHeight = this.textureHeight;
      this.cubes.forEach(t -> m.cubes.add(t.copy()));
      return m;
   }

   public TblModel inverted() {
      TblModel m = this.copy();
      m.cubes.forEach(TblCube::invert);
      return m;
   }

   @Override
   public ITblModel inflated(float amount) {
      TblModel m = this.copy();
      m.cubes.forEach(t -> t.inflate(amount));
      return m;
   }
}
