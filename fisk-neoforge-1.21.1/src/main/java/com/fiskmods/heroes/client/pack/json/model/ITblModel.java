// Port fiel do original 1.7.10 (Fase 6a) - contrato de modelo tbl.
package com.fiskmods.heroes.client.pack.json.model;

public interface ITblModel {
   TblModelBase create();

   ITblModel copy();

   ITblModel inverted();

   ITblModel inflated(float var1);
}
