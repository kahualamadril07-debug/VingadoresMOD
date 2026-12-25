package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.common.hero.Hero;

/** Port fiel de FabricatorNode (1.7.10) — no da arvore de fabricacao; API original preservada; arvore na fase 3 lote formulas. */
public class FabricatorNode {
   private String name = "";
   private Hero suit;

   public FabricatorNode() {
   }

   public String getName() {
      return this.name;
   }

   public String getLocalizedName() {
      return this.name; // fiel: nome localizado do no (fase 3 lote formulas)
   }

   public Hero getSuit() {
      return this.suit;
   }
}
