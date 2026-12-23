package com.fiskmods.heroes.marketplace;

public class MarketplaceException extends Exception {
   public MarketplaceException(String message, Throwable cause) {
      super(message, cause);
   }

   public MarketplaceException(String message) {
      super(message);
   }

   public MarketplaceException(Throwable cause) {
      super(cause);
   }
}
