package com.fiskmods.heroes.util.connection;

import java.io.IOException;

public class NoCertificateException extends IOException {
   public NoCertificateException() {
   }

   public NoCertificateException(String message, Throwable cause) {
      super(message, cause);
   }

   public NoCertificateException(String message) {
      super(message);
   }

   public NoCertificateException(Throwable cause) {
      super(cause);
   }
}
