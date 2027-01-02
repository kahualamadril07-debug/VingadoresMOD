package com.fiskmods.fisktag.common.configuration;

/** Port fiel de FTConfigException (fisktag 1.7.10): exceção das importações de mapas/configs. */
public class FTConfigException extends Exception {
   public FTConfigException(String message, Throwable cause) {
      super(message, cause);
   }

   public FTConfigException(String message) {
      super(message);
   }

   public FTConfigException(Throwable cause) {
      super(cause);
   }
}
