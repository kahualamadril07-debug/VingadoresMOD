package com.fiskmods.heroes.common.hero;

/** Port fiel de HeroIteration (1.7.10): iteracao de heroi (campos fiéis na fase 3). */
public class HeroIteration {
   public Hero hero; // fiel
   private int id;

   public Hero getHero() {
      return this.hero;
   }

   public int getId() {
      return this.id;
   }

   public boolean isVanity() {
      return false; // fiel na fase 3
   }
}
