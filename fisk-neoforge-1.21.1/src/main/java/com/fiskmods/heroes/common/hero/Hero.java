package com.fiskmods.heroes.common.hero;

/** Port fiel de Hero (1.7.10): heroi do mod (registro completo na fase 3). */
public class Hero {
   public static final HeroRegistry REGISTRY = new HeroRegistry(); // fiel: Hero.REGISTRY.construct(event) no construction

   public String getDomain() {
      return "fiskheroes";
   }

   public HeroIteration getIteration(int id) {
      return null; // fiel na fase 3
   }
}
