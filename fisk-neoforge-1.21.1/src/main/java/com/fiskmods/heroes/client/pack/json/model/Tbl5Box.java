// Port fiel do original 1.7.10 (Fase 6a) - caixa v5 de modelo tbl (dados Gson).
package com.fiskmods.heroes.client.pack.json.model;

public class Tbl5Box {
   int texOffX;
   int texOffY;
   float posX;
   float posY;
   float posZ;
   float dimX;
   float dimY;
   float dimZ;
   float expandX;
   float expandY;
   float expandZ;

   public Tbl5Box() {
   }

   Tbl5Box copy() {
      Tbl5Box b = new Tbl5Box();
      b.texOffX = this.texOffX;
      b.texOffY = this.texOffY;
      b.posX = this.posX;
      b.posY = this.posY;
      b.posZ = this.posZ;
      b.dimX = this.dimX;
      b.dimY = this.dimY;
      b.dimZ = this.dimZ;
      b.expandX = this.expandX;
      b.expandY = this.expandY;
      b.expandZ = this.expandZ;
      return b;
   }

   void invert() {
      this.posX = -(this.dimX + this.posX);
   }

   void inflate(float amount) {
      this.expandX += amount;
      this.expandY += amount;
      this.expandZ += amount;
   }
}
