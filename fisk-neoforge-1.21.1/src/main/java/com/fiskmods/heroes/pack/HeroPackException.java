package com.fiskmods.heroes.pack;

/** Port fiel de HeroPackException (1.7.10). */
public class HeroPackException extends Exception {
   public HeroPackException(String message, Throwable cause) {
      super(message, cause);
   }

   public HeroPackException(String message) {
      super(message);
   }

   public HeroPackException(Throwable cause) {
      super(cause);
   }
}
