package com.fiskmods.heroes.pack;

/** Port fiel de HeroPackDuplicateException (1.7.10): domínio duplicado — lógica original integral. */
public class HeroPackDuplicateException extends HeroPackException {
   public final String domain;
   public final String fileName;
   public final String otherFileName;

   public HeroPackDuplicateException(String message, String domain, String fileName, String otherFileName) {
      super(message);
      this.domain = domain;
      this.fileName = fileName;
      this.otherFileName = otherFileName;
   }
}
