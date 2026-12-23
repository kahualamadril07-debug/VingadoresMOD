package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.gui.heropacks.GuiScreenHeroPacks;
import com.fiskmods.heroes.common.SetListener;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledConsumer;
import com.fiskmods.heroes.util.function.HandledSupplier;
import com.google.gson.JsonParseException;
import com.fiskmods.heroes.common.network.Side;
import com.fiskmods.heroes.common.compat.SideOnly;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import com.fiskmods.heroes.common.compat.ICommandSender;

public class LocalMarketplace {
   public static final String DIRECTORY = ".marketplace/";
   public static final String INDEX_FILE = "index.json";
   final Map<String, MarketplaceInstallation> installations = new HashMap<>();
   final Set<String> disabled = new HashSet<>();
   private transient File directory;
   private transient Consumer<MarketplaceException> exceptionHandler;
   private final transient SetListener<String> toggleListener = new SetListener<>();

   private LocalMarketplace() {
   }

   private LocalMarketplace setup(File dir, Consumer<MarketplaceException> error) {
      this.directory = dir;
      this.exceptionHandler = error;
      this.toggleListener.startWatching(this.disabled);
      return this;
   }

   public File getDirectory() {
      return this.directory;
   }

   public <T> T get(HandledSupplier<T, MarketplaceException> r) {
      try {
         return r.get();
      } catch (MarketplaceException e) {
         e.printStackTrace();
         this.exceptionHandler.accept(e);
         return null;
      }
   }

   <T> Future<T> submit(HandledSupplier<T, MarketplaceException> s) {
      return RemoteMarketplace.EXECUTOR.submit(() -> this.get(s));
   }

   public void save() throws IOException {
      synchronized (LocalMarketplace.class) {
         this.directory.mkdirs();

         try (OutputStream out = new FileOutputStream(new File(this.directory, "index.json"))) {
            String s;
            synchronized (this) {
               s = RemoteMarketplace.GSON.toJson(this);
            }

            out.write(s.getBytes(StandardCharsets.UTF_8));
            out.flush();
         }
      }
   }

   public boolean isInstalled(String domain) {
      synchronized (this) {
         return this.installations.containsKey(domain);
      }
   }

   public boolean isInstalled(MarketplacePack pack) {
      return this.isInstalled(pack.domain);
   }

   public MarketplaceInstallation getInstallation(String domain) {
      synchronized (this) {
         return this.installations.get(domain);
      }
   }

   public boolean isInstalled(String domain, CFFile file) {
      synchronized (this) {
         MarketplaceInstallation installation = this.getInstallation(domain);
         return installation != null && installation.matches(file);
      }
   }

   public boolean isInstalled(MarketplacePack pack, CFFile file) {
      return this.isInstalled(pack.domain, file);
   }

   public Future<MarketplaceHandler.InstallationResult> install(ICommandSender sender, MarketplacePack pack) {
      return FiskHeroes.proxy.getMarketplaceHandler().install(sender, this, pack);
   }

   public Future<MarketplaceHandler.InstallationResult> uninstall(ICommandSender sender, String domain) {
      return FiskHeroes.proxy.getMarketplaceHandler().uninstall(sender, this, domain);
   }

   public Future<MarketplaceHandler.InstallationResult> update(ICommandSender sender, MarketplacePack pack) {
      return FiskHeroes.proxy.getMarketplaceHandler().update(sender, this, pack);
   }

   @SideOnly(Side.CLIENT)
   public void exit(GuiScreenHeroPacks.ExitState exitState, SetListener<File> listener) throws IOException {
      File uninstalled = new File(this.directory, ".uninstalled/");
      if (exitState == GuiScreenHeroPacks.ExitState.EXIT) {
         synchronized (HeroPackLoader.FILE_LOCK) {
            listener.additions().forEach(t -> t.delete());
            listener.removals().forEach(t -> {
               try {
                  FileHelper.returnFiles(t, uninstalled, this.directory);
               } catch (IOException e) {
                  e.printStackTrace();
               }
            });
         }
      }

      if (exitState != GuiScreenHeroPacks.ExitState.RETURNING && uninstalled.exists()) {
         FileHelper.deleteDirectory(uninstalled, null);
      }

      if (exitState == GuiScreenHeroPacks.ExitState.DONE) {
         this.save();
      }
   }

   public boolean isDisabled(String fileName) {
      synchronized (this) {
         return this.disabled.contains(fileName);
      }
   }

   public void toggle(String fileName) {
      synchronized (this) {
         if (!this.disabled.remove(fileName)) {
            this.disabled.add(fileName);
         }
      }
   }

   public boolean hasToggleChanged() {
      synchronized (this) {
         return this.toggleListener.hasChanged();
      }
   }

   public static synchronized File setupDirectory(File dir) {
      try {
         dir = new File(dir, ".marketplace/");
         dir.mkdirs();
         String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
         if (os.contains("win")) {
            Files.setAttribute(dir.toPath(), "dos:hidden", true);
         } else if (os.contains("mac")) {
            Runtime.getRuntime().exec("chflags hidden " + dir.getAbsolutePath());
         }

         return dir;
      } catch (Exception e) {
         HeroPackEngine.LOGGER.warn("Failed to create heropack marketplace directory!", e);
         return null;
      }
   }

   public static LocalMarketplace load(File dir, Consumer<MarketplaceException> error) throws MarketplaceException {
      synchronized (LocalMarketplace.class) {
         File file = new File(dir, "index.json");
         if (file.exists()) {
            LocalMarketplace var7;
            try (Reader reader = new FileReader(file)) {
               LocalMarketplace marketplace = (LocalMarketplace)RemoteMarketplace.GSON.fromJson(reader, LocalMarketplace.class);
               if (marketplace == null) {
                  throw new MarketplaceException("Could not load marketplace index: null");
               }

               var7 = marketplace.setup(dir, error);
            } catch (JsonParseException e) {
               throw new MarketplaceException("Could not parse marketplace index JSON: " + e, e);
            } catch (IOException e) {
               throw new MarketplaceException("Could not read marketplace index: " + e, e);
            }

            return var7;
         } else {
            return new LocalMarketplace().setup(dir, error);
         }
      }
   }

   public static Future<?> init(
      File dir, HandledConsumer<LocalMarketplace, MarketplaceException> success, Consumer<MarketplaceException> fail, Consumer<MarketplaceException> error
   ) {
      return RemoteMarketplace.EXECUTOR.submit(() -> {
         try {
            success.accept(load(dir, error));
         } catch (MarketplaceException e) {
            e.printStackTrace();
            fail.accept(e);
         }
      });
   }
}
