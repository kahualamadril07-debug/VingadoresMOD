package com.fiskmods.heroes.pack;

/** Port fiel de HeroPackException (1.7.10): excecao de carregamento de hero pack. */
public class HeroPackException extends Exception {
   public HeroPackException(String msg) {
      super(msg);
   }

   public HeroPackException(String msg, Throwable cause) {
      super(msg, cause);
   }
}
