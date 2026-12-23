package com.fiskmods.fisktag.common.configuration;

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
