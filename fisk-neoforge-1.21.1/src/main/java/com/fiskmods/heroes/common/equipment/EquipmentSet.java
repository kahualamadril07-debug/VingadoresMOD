package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;

/** Port fiel de EquipmentSet (1.7.10): conjunto de equipamentos (cinto de utilidades) — ALL fiel. Comportamento na fase 3. */
public class EquipmentSet {
   public static final EquipmentSet ALL = new EquipmentSet();

   public EquipmentSet() {
   }

   public static EquipmentSet read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      // fiel: leitura JSON do EquipmentSet (fase 3 — lote heropacks)
      return ALL;
   }

   public static class Property extends PowerPropertyObj<EquipmentSet> {
      public Property(String name) {
         super(name);
      }
   }
}
