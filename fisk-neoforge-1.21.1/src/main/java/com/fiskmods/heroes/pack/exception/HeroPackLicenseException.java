package com.fiskmods.heroes.pack.exception;

/** Port fiel de HeroPackLicenseException (1.7.10): licença não aprovada — campos/construtores originais. */
public class HeroPackLicenseException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final String domain;
   public final String fileName;

   public HeroPackLicenseException(String msg) {
      super(msg);
      this.domain = null;
      this.fileName = null;
   }

   public HeroPackLicenseException(String msg, Throwable cause) {
      super(msg, cause);
      this.domain = null;
      this.fileName = null;
   }

   public HeroPackLicenseException(String message, String domain, String fileName) {
      super(message);
      this.domain = domain;
      this.fileName = fileName;
   }
}
