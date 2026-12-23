package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.common.network.MessageMarketplaceLicense;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledRunnable;
import java.io.File;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.FutureTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;

public class ServerMarketplaceHandler extends MarketplaceHandler {
   private final AtomicReference<MarketplaceLicense.LicenseCallback> licenseReference = new AtomicReference<>();
   private final AtomicBoolean busy = new AtomicBoolean();

   public ServerMarketplaceHandler() {
      super(new MarketplaceTracker.ServerImpl());
   }

   public void respond(boolean response) {
      this.licenseReference.getAndUpdate(t -> {
         if (t != null) {
            t.respond(response);
         }

         return null;
      });
   }

   @Override
   protected boolean isServer() {
      return true;
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> install(ICommandSender sender, LocalMarketplace marketplace, MarketplacePack pack) {
      return this.startTask(() -> this.tryInstall(sender, marketplace, pack, null));
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> uninstall(ICommandSender sender, LocalMarketplace marketplace, String domain) {
      return this.startTask(() -> this.tryUninstall(sender, marketplace, domain, File::delete));
   }

   @Override
   public Future<MarketplaceHandler.InstallationResult> update(ICommandSender sender, LocalMarketplace marketplace, MarketplacePack pack) {
      return this.startTask(() -> {
         AtomicReference<HandledRunnable<Exception>> undo = new AtomicReference<>();
         MarketplaceInstallation prev = marketplace.getInstallation(pack.domain);
         MarketplaceHandler.InstallationResult res = this.tryUninstall(sender, marketplace, pack.domain, file -> {
            File dir = new File(marketplace.getDirectory(), ".uninstalled/");
            dir.mkdirs();
            File dest = new File(dir, file.getName());
            FileHelper.move(file, dest);
            undo.set(() -> {
               FileHelper.move(dest, file);
               dir.delete();
            });
         });
         if (res != MarketplaceHandler.InstallationResult.SUCCESS) {
            undo.get().run();
            return res;
         }

         try {
            res = this.tryInstall(sender, marketplace, pack, prev, null);
         } catch (Exception e) {
            undo.get().run();
            throw e;
         }

         if (res != MarketplaceHandler.InstallationResult.SUCCESS) {
            undo.get().run();
         }

         return res;
      });
   }

   private Future<MarketplaceHandler.InstallationResult> startTask(Callable<MarketplaceHandler.InstallationResult> callable) {
      FutureTask<MarketplaceHandler.InstallationResult> task = new FutureTask<>(callable);
      task.run();
      return task;
   }

   @Override
   protected MarketplaceHandler.InstallationResult tryInstall(
      ICommandSender sender,
      LocalMarketplace marketplace,
      MarketplacePack pack,
      MarketplaceInstallation prev,
      Consumer<MarketplaceLicense.LicenseCallback> licenseCallback
   ) throws MarketplaceException {
      if (!this.busy.get() && this.busy.compareAndSet(false, true)) {
         try {
            return super.tryInstall(sender, marketplace, pack, prev, t -> {
               this.licenseReference.set(t);
               if (sender instanceof EntityPlayerMP) {
                  SHNetworkManager.wrapper.sendTo(new MessageMarketplaceLicense.Query(t.fileName, t.text), (EntityPlayerMP)sender);
               }

               MinecraftServer server = MinecraftServer.func_71276_C();
               if (server != null) {
                  server.func_145747_a(new ChatComponentText("To install " + t.fileName + ", you must first agree to its license as follows:"));
                  server.func_145747_a(new ChatComponentText(""));

                  for (String line : t.text.split("\n")) {
                     server.func_145747_a(new ChatComponentText("    " + line));
                  }

                  server.func_145747_a(new ChatComponentText(""));
                  server.func_145747_a(new ChatComponentText("To agree to or deny these terms, please use:"));
                  server.func_145747_a(new ChatComponentText("/heropacks license <agree|deny>"));
               }
            });
         } finally {
            this.busy.set(false);
         }
      } else {
         return this.licenseReference.get() != null ? MarketplaceHandler.InstallationResult.AWAITING_LICENSE : MarketplaceHandler.InstallationResult.BUSY;
      }
   }
}
