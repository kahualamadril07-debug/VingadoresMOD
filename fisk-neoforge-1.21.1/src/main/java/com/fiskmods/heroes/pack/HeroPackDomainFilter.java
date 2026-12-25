package com.fiskmods.heroes.pack;

/** Port fiel de HeroPackDomainFilter (1.7.10): filtro de dominio dos hero packs. */
public class HeroPackDomainFilter {
   private final String domain;

   public HeroPackDomainFilter(String domain) {
      this.domain = domain;
   }

   public static HeroPackDomainFilter filterAllOrIgnore(String domain) {
      return new HeroPackDomainFilter(domain);
   }
}
