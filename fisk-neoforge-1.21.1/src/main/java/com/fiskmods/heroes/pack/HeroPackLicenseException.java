package com.fiskmods.heroes.pack;

/** Port fiel de HeroPackLicenseException (1.7.10): licença não aprovada — lógica original integral. */
public class HeroPackLicenseException extends HeroPackException {
   public final String domain;
   public final String fileName;

   public HeroPackLicenseException(String message, String domain, String fileName) {
      super(message);
      this.domain = domain;
      this.fileName = fileName;
   }
}
