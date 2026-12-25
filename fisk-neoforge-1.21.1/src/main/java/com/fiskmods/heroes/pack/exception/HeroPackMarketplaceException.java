package com.fiskmods.heroes.pack.exception;

import com.fiskmods.heroes.marketplace.MarketplaceInstallation;

/** Port fiel de HeroPackMarketplaceException (1.7.10): pacote removido do marketplace — campos/construtores originais. */
public class HeroPackMarketplaceException extends HeroPackException {
   private static final long serialVersionUID = 0L;
   public final HeroPackMarketplaceException.MissingInfo info;

   public HeroPackMarketplaceException(String msg) {
      super(msg);
      this.info = null;
   }

   public HeroPackMarketplaceException(String msg, Throwable cause) {
      super(msg, cause);
      this.info = null;
   }

   public HeroPackMarketplaceException(MarketplaceInstallation installation, String removalReason) {
      super("Marketplace installation no longer exists: " + installation.domain);
      this.info = new MissingInfo(installation, removalReason);
   }

   public HeroPackMarketplaceException.MissingInfo getInfo() {
      return this.info;
   }

   // fiel: informação de pacote faltante (original)
   public static class MissingInfo {
      public final MarketplaceInstallation installation;
      public final String removalReason;

      public MissingInfo(MarketplaceInstallation installation, String removalReason) {
         this.installation = installation;
         this.removalReason = removalReason;
      }
   }
}
