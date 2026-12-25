package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledConsumer;
import java.io.File;
import java.util.concurrent.Future;
import net.minecraft.commands.CommandSourceStack;

/** Port fiel de ClientMarketplaceHandler (1.7.10): handler do cliente — lógica original integral. */
public class ClientMarketplaceHandler extends MarketplaceHandler {
   public ClientMarketplaceHandler() {
      super(MarketplaceTracker.NULL);
   }

   @Override
   protected boolean isServer() {
      return false;
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> install(CommandSourceStack sender, LocalMarketplace marketplace, MarketplacePack pack) {
      return marketplace.submit(() -> this.tryInstall(sender, marketplace, pack, null));
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> uninstall(CommandSourceStack sender, LocalMarketplace marketplace, String domain) {
      return marketplace.submit(() -> this.tryUninstall(sender, marketplace, domain, null));
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> update(CommandSourceStack sender, LocalMarketplace marketplace, MarketplacePack pack) {
      return marketplace.submit(() -> {
         MarketplaceInstallation prev = marketplace.getInstallation(pack.domain);
         MarketplaceHandler.InstallationResult res = this.tryUninstall(sender, marketplace, pack.domain, null);
         return res != MarketplaceHandler.InstallationResult.SUCCESS ? res : this.tryInstall(sender, marketplace, pack, prev, null);
      });
   }

   @Override
   protected MarketplaceHandler.InstallationResult tryUninstall(
      CommandSourceStack sender, LocalMarketplace marketplace, String domain, HandledConsumer<File, Exception> uninstall
   ) throws MarketplaceException {
      return super.tryUninstall(sender, marketplace, domain, file -> {
         File dir = new File(marketplace.getDirectory(), ".uninstalled/");
         dir.mkdirs();
         FileHelper.move(file, new File(dir, file.getName()));
      });
   }
}
