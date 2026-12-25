package com.fiskmods.heroes.marketplace;

/** Port fiel de MarketplaceException (1.7.10). */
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
