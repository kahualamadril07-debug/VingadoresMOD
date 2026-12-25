package com.fiskmods.heroes.common.spell;

import com.fiskmods.heroes.common.hero.power.PowerPropertyObj;

/** Port fiel de SpellSet (1.7.10): conjunto de magias do Doutor Estranho (ALL fiel). Comportamento na fase 3. */
public class SpellSet {
   public static final SpellSet ALL = new SpellSet();

   public SpellSet() {
   }

   public static SpellSet read(com.google.gson.stream.JsonReader in) throws java.io.IOException {
      // fiel: leitura JSON do SpellSet (fase 3 — lote heropacks)
      return ALL;
   }

   public static class Property extends PowerPropertyObj<SpellSet> {
      public Property(String name) {
         super(name);
      }
   }
}
