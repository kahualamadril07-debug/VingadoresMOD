package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFileIndex;
import com.fiskmods.heroes.marketplace.curse.schemas.CFMod;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledConsumer;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import net.minecraft.commands.CommandSourceStack;
import org.apache.commons.io.IOUtils;

/** Port fiel de MarketplaceHandler (1.7.10): instalação/desinstalação do marketplace — lógica original integral. */
public abstract class MarketplaceHandler {
   public final MarketplaceTracker tracker;

   public MarketplaceHandler(MarketplaceTracker tracker) {
      this.tracker = tracker;
   }

   protected abstract boolean isServer();

   public abstract Future<MarketplaceHandler.InstallationResult> install(CommandSourceStack sender, LocalMarketplace marketplace, MarketplacePack pack);

   public abstract Future<MarketplaceHandler.InstallationResult> uninstall(CommandSourceStack sender, LocalMarketplace marketplace, String domain);

   public abstract Future<MarketplaceHandler.InstallationResult> update(CommandSourceStack sender, LocalMarketplace marketplace, MarketplacePack pack);

   protected MarketplaceHandler.InstallationResult tryInstall(
      CommandSourceStack sender,
      LocalMarketplace marketplace,
      MarketplacePack pack,
      MarketplaceInstallation prev,
      Consumer<MarketplaceLicense.LicenseCallback> licenseCallback
   ) throws MarketplaceException {
      CFMod mod = pack.getMod();
      CFFileIndex index = mod.latestFile();
      CFFile file = index.getFile();
      if (file == null && !index.isLoading()) {
         file = index.query();
      }

      if (file.downloadManager.isInProgress()) {
         return MarketplaceHandler.InstallationResult.BUSY;
      }

      synchronized (HeroPackLoader.FILE_LOCK) {
         MarketplaceInstallation installation = new MarketplaceInstallation(pack.domain, file);
         File f = new File(marketplace.getDirectory(), file.fileName);
         File pendingDir = null;
         if (this.isServer() && licenseCallback != null && installation.license != null && !installation.matchesLicense(prev)) {
            pendingDir = new File(marketplace.getDirectory(), ".pending/");
            pendingDir.mkdirs();
            f = new File(pendingDir, file.fileName);
         }

         InputStream in = file.downloadManager.start();

         try (FileOutputStream out = new FileOutputStream(f)) {
            IOUtils.copy(in, out);
         } catch (Exception e) {
            throw new MarketplaceException("Could not install file: " + e, e);
         } finally {
            IOUtils.closeQuietly(in);
         }

         if (pendingDir != null && f.exists()) {
            try {
               AtomicInteger keepAlive = new AtomicInteger();
               licenseCallback.accept(installation.license.makeCallback(f, response -> keepAlive.set(response ? 1 : -1)));

               while (keepAlive.get() == 0) {
               }

               if (keepAlive.get() < 0) {
                  f.delete();
                  return MarketplaceHandler.InstallationResult.LICENSE_DENIED;
               }

               installation.license.agreed = true;
            } catch (Exception e) {
               f.delete();
               throw new MarketplaceException("Could not read license: " + e, e);
            }

            try {
               FileHelper.move(f, new File(marketplace.getDirectory(), file.fileName));
            } catch (Exception e) {
               throw new MarketplaceException("Could not move installed file: " + e, e);
            }
         }

         MarketplaceHandler.InstallationResult var10000;
         synchronized (marketplace) {
            marketplace.installations.put(pack.domain, installation);
            this.tracker.install(pack.domain);
            var10000 = MarketplaceHandler.InstallationResult.SUCCESS;
         }

         return var10000;
      }
   }

   protected MarketplaceHandler.InstallationResult tryInstall(
      CommandSourceStack sender, LocalMarketplace marketplace, MarketplacePack pack, Consumer<MarketplaceLicense.LicenseCallback> licenseCallback
   ) throws MarketplaceException {
      return this.tryInstall(sender, marketplace, pack, null, licenseCallback);
   }

   protected MarketplaceHandler.InstallationResult tryUninstall(
      CommandSourceStack sender, LocalMarketplace marketplace, String domain, HandledConsumer<File, Exception> uninstall
   ) throws MarketplaceException {
      MarketplaceInstallation installation;
      synchronized (marketplace) {
         installation = marketplace.installations.get(domain);
      }

      File file;
      if (installation != null && (file = new File(marketplace.getDirectory(), installation.fileName)).exists()) {
         synchronized (HeroPackLoader.FILE_LOCK) {
            try {
               uninstall.accept(file);
            } catch (Exception e) {
               throw new MarketplaceException("Could not uninstall file: " + e, e);
            }
         }

         synchronized (marketplace) {
            marketplace.installations.remove(domain);
            marketplace.disabled.remove(installation.fileName);
            this.tracker.uninstall(domain);
            return MarketplaceHandler.InstallationResult.SUCCESS;
         }
      } else {
         return MarketplaceHandler.InstallationResult.NOT_FOUND;
      }
   }

   public enum InstallationResult {
      BUSY,
      AWAITING_LICENSE,
      LICENSE_DENIED,
      SUCCESS,
      NOT_FOUND;

      InstallationResult() {
      }
   }
}
