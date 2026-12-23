package com.fiskmods.heroes.common.proxy;

import com.fiskmods.heroes.marketplace.MarketplaceHandler;
import com.fiskmods.heroes.marketplace.ServerMarketplaceHandler;

public class ServerProxy extends CommonProxy {
   private final MarketplaceHandler marketplaceHandler = new ServerMarketplaceHandler();

   public ServerProxy() {
   }

   @Override
   public MarketplaceHandler getMarketplaceHandler() {
      return this.marketplaceHandler;
   }
}
