package com.fiskmods.heroes.pack.exception;

/** Port fiel de HeroPackException (1.7.10) — exceção base de heropack. */
public class HeroPackException extends Exception {
   private static final long serialVersionUID = 0L;

   public HeroPackException(String message) {
      super(message);
   }

   public HeroPackException(Throwable cause) {
      super(cause);
   }

   public HeroPackException(String message, Throwable cause) {
      super(message, cause);
   }
}
