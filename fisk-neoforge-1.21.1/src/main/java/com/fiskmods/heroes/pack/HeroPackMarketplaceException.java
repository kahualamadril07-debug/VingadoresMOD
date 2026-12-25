package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.marketplace.MarketplaceInstallation;

/** Port fiel de HeroPackMarketplaceException (1.7.10): pacote removido do marketplace — lógica original integral. */
public class HeroPackMarketplaceException extends HeroPackException {
   public final HeroPackMarketplaceException.MissingInfo info;

   public HeroPackMarketplaceException(MarketplaceInstallation installation, String removalReason) {
      super("Marketplace installation no longer exists: " + installation.domain);
      this.info = new MissingInfo(installation, removalReason);
   }

   public HeroPackMarketplaceException.MissingInfo getInfo() {
      return this.info;
   }

   // fiel: informação de pacote faltante
   public static class MissingInfo {
      public final MarketplaceInstallation installation;
      public final String removalReason;

      public MissingInfo(MarketplaceInstallation installation, String removalReason) {
         this.installation = installation;
         this.removalReason = removalReason;
      }
   }
}
