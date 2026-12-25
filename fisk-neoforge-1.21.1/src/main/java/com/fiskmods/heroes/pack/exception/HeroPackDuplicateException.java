package com.fiskmods.heroes.pack.exception;

/** Port fiel de HeroPackDuplicateException (1.7.10): domínio duplicado — campos/construtores originais. */
public class HeroPackDuplicateException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final String domain;
   public final String fileName;
   public final String otherFileName;

   public HeroPackDuplicateException(String msg) {
      super(msg);
      this.domain = null;
      this.fileName = null;
      this.otherFileName = null;
   }

   public HeroPackDuplicateException(String message, String domain, String fileName, String otherFileName) {
      super(message);
      this.domain = domain;
      this.fileName = fileName;
      this.otherFileName = otherFileName;
   }
}
