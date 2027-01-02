package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.pack.exception.HeroPackException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import com.fiskmods.heroes.pack.exception.HeroPackDuplicateException;
import com.fiskmods.heroes.pack.exception.HeroPackLicenseException;
import com.fiskmods.heroes.pack.exception.HeroPackMarketplaceException;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.common.fabricator.FabricatorRegistry;
import com.fiskmods.fisktag.common.configuration.FiskTagConfigRegistry;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.PowerRegistry;
import com.fiskmods.heroes.marketplace.LocalMarketplace;
import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.MarketplaceInstallation;
import com.fiskmods.heroes.marketplace.RemoteMarketplace;
import com.fiskmods.heroes.pack.js.ExternalFileMap;
import com.fiskmods.heroes.util.function.HandledPredicate;
import com.mojang.logging.LogUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * Port fiel de HeroPackLoader (1.7.10): carregador de heropacks (reload/registros/marketplace) — lógica original integral;
 * CreativeTabFiskHeroes.filter na fase 7; ClientEventHandler/logError cliente na fase 4.
 */
public class HeroPackLoader {
   public static final Object FILE_LOCK = new Object();
   public static final Object RELOAD_LOCK = new Object();
   public static final HeroPackLoader INSTANCE = new HeroPackLoader();
   private static final Logger LOGGER = LogUtils.getLogger();
   private final BackupMap<String, PackReference> packs = new BackupMap<>();
   private final BackupMap<String, PackSounds> packSounds = new BackupMap<>();
   private final List<IRestorableRegistry> registries = new ArrayList<>();
   private final List<Runnable> postInit = new ArrayList<>();
   private PackReference.Filter packFilter;
   private boolean reloading;

   HeroPackLoader() {
      this.registries.add(DamageTypeRegistry.INSTANCE);
      this.registries.add(PowerRegistry.INSTANCE);
      this.registries.add(Hero.REGISTRY);
      this.registries.add(DataVar.REGISTRY);
      this.registries.add(FabricatorRegistry.INSTANCE);
      this.registries.add(FiskTagWeaponRegistry.INSTANCE);
      this.registries.add(FiskTagConfigRegistry.INSTANCE);
   }

   public static boolean isReloading() {
      return INSTANCE.reloading;
   }

   // fiel: Conditional original (ifPresent action/orElse + get(Supplier) -> Optional)
   public static com.fiskmods.heroes.util.function.Conditional loaded() {
      return new com.fiskmods.heroes.util.function.Conditional() {
         @Override
         public void ifPresent(Runnable action, Runnable orElse) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               (HeroPackLoader.INSTANCE.reloading ? orElse : action).run();
            }
         }

         @Override
         public <T> Optional<T> get(Supplier<T> value) {
            synchronized (HeroPackLoader.RELOAD_LOCK) {
               return HeroPackLoader.INSTANCE.reloading ? Optional.empty() : Optional.ofNullable(value.get());
            }
         }
      };
   }

   public Collection<PackReference> getPacks() {
      return this.packs.values();
   }

   public int getVisiblePacks() {
      return (int)this.packs.values().stream().filter(t -> !t.hidden).count();
   }

   public PackReference getPack(String domain) {
      return this.packs.get(domain);
   }

   public PackReference.Filter getPackFilter() {
      return this.packFilter;
   }

   public Collection<PackSounds> getSounds() {
      return this.packSounds.values();
   }

   public PackSounds getSounds(String domain) {
      return this.packSounds.get(domain);
   }

   public void postInit(Runnable r) {
      this.postInit.add(r);
   }

   private int reloadFromFiles(
      File packs,
      boolean sensitive,
      boolean marketplace,
      HandledPredicate<HeroPackInfo, HeroPackException> pred,
      AbstractHeroPackSerializer serializer,
      ReloadContainer reload
   ) throws HeroPackException {
      int packCount = 0;
      if (packs != null && (packs.isDirectory() || packs.mkdirs())) {
         File[] files = packs.listFiles(HeroPackInfo.PACK_FILTER);
         if (files != null) {
            List<File> list = new LinkedList<>(Arrays.asList(files));
            list.sort(Comparator.naturalOrder());

            for (File file : files) {
               try {
                  HeroPackInfo info = new HeroPackInfo(file, false);
                  if (info.isValid()) {
                     LOGGER.info("Discovered {}", file.getName());
                  }

                  if (info.discover(null) && (pred == null || pred.test(info))) {
                     if (reload.packs.containsKey(info.getDomain())) {
                        String other = reload.packs.values().stream().filter(t -> t.domain.equals(info.domain)).map(t -> t.fileName).findAny().orElse(null);
                        throw new HeroPackDuplicateException(
                           "Duplicate heropack domain: " + info.domain + " - " + info.fileLocation.getName() + ", " + other,
                           info.domain,
                           info.fileLocation.getName(),
                           other
                        );
                     }

                     HeroPack pack = new HeroPack(file, marketplace, HeroPackDomainFilter.filterDataOrWarn(info.getDomain()));
                     LOGGER.info("Loading {}...", file.getName());
                     if (pack.reload(serializer, reload)) {
                        if (pack.getHeroes() != null) {
                           reload.heroes.putAll(pack.getHeroes());
                        }

                        reload.inject(pack);
                        LOGGER.info("Loaded HeroPack {} ({})", pack.getName(), file.getName());
                        packCount++;
                     }
                  }
               } catch (HeroPackMarketplaceException e) {
                  LOGGER.info("Skipping loading of marketplace installation {}, as it no longer exists on the marketplace", file.getName());
                  HeroPackEngine.getMissingMarketplacePacks().add(e.getInfo());
               } catch (HeroPackVersionException | HeroPackDuplicateException | HeroPackLicenseException e) {
                  if (sensitive || FMLEnvironment.dist.isDedicatedServer() && e instanceof HeroPackLicenseException) {
                     throw e;
                  }

                  e.printStackTrace();
               } catch (Exception e) {
                  if (sensitive) {
                     throw new HeroPackException(String.format("HeroPack %s failed to read properly", file.getName()), e);
                  }

                  HeroPackEngine.warnWithPath2(file.getName(), "HeroPack {} failed to read properly, it will be ignored", file.getName());
                  e.printStackTrace();
               }
            }
         }

         return packCount;
      } else {
         throw new HeroPackException("Failed to create HeroPack directory: " + packs);
      }
   }

   private int reloadFromMarketplace(File packs, AbstractHeroPackSerializer serializer, ReloadContainer reload) throws HeroPackException {
      LOGGER.info("Indexing marketplace files...");
      File dir = LocalMarketplace.setupDirectory(packs);
      if (dir == null) {
         return 0;
      }

      try {
         LocalMarketplace marketplace = LocalMarketplace.load(dir, ex -> {
            throw new RuntimeException(ex);
         });
         AtomicInteger validate = new AtomicInteger();
         Future<Void> validator = RemoteMarketplace.EXECUTOR.submit(() -> {
            com.fiskmods.heroes.marketplace.ApiKeys.load();
            RemoteMarketplace.load();
            return null;
         });
         LOGGER.info("Searching marketplace installations...");
         return this.reloadFromFiles(
            dir,
            false,
            true,
            t -> {
               if (marketplace.isDisabled(t.fileLocation.getName())) {
                  return false;
               }

               MarketplaceInstallation installation = marketplace.getInstallation(t.domain);
               if (installation == null) {
                  return false;
               }

               if (validate.get() == 0) {
                  try {
                     validator.get();
                     validate.set(1);
                  } catch (InterruptedException | ExecutionException ex) {
                     LOGGER.warn("Connecting to marketplace failed, skipping validation step", ex);
                     validate.set(-1);
                  }
               }

               if (validate.get() > 0 && !RemoteMarketplace.getCachedPacks().stream().anyMatch(pack -> t.domain.equals(pack.domain))) {
                  throw new HeroPackMarketplaceException(installation, RemoteMarketplace.getRemovalReason(t.domain));
               } else if (installation.license != null && !installation.license.agreed && !FMLEnvironment.dist.isClient()) {
                  throw new HeroPackLicenseException(
                     "License has not been approved by user: " + t.domain + ", " + t.fileLocation.getName(), t.domain, t.fileLocation.getName()
                  );
               } else {
                  return true;
               }
            },
            serializer,
            reload
         );
      } catch (MarketplaceException | RuntimeException e) {
         LOGGER.error("Loading marketplace HeroPacks FAILED!", e);
         return 0;
      }
   }

   public int reload(File packs, boolean sensitive, AbstractHeroPackSerializer serializer) throws HeroPackException {
      LOGGER.info("Reloading HeroPacks...");

      try {
         ReloadContainer reload = new ReloadContainer();
         this.reset();
         int packCount = Hero.REGISTRY.reloadNatives(reload);
         LOGGER.info("Searching local files...");
         packCount += this.reloadFromFiles(packs, sensitive, false, null, serializer, reload);
         packCount += this.reloadFromMarketplace(packs, serializer, reload);
         this.finalize(reload);
         LOGGER.info("Successfully loaded {} HeroPack(s)! ({} heroes and {} powers)", packCount, Hero.REGISTRY.size(), PowerRegistry.size());
         return packCount;
      } catch (HeroPackException e) {
         this.restore();
         LOGGER.error("Loading HeroPacks FAILED!");
         throw e;
      } catch (RuntimeException e) {
         this.restore();
         LOGGER.error("Loading HeroPacks FAILED!");
         throw e;
      }
   }

   public int reloadFrom(AbstractHeroPackSerializer serializer) throws HeroPackException {
      if (serializer == null) {
         throw new HeroPackException("serializer must not be null!", new NullPointerException());
      }

      LOGGER.info("Reloading HeroPacks...");

      try {
         ReloadContainer reload = new ReloadContainer();
         this.reset();
         int packCount = Hero.REGISTRY.reloadNatives(reload);
         packCount += serializer.reload(reload);
         this.finalize(reload);
         LOGGER.info("Successfully loaded {} HeroPack(s)! ({} heroes and {} powers)", packCount, Hero.REGISTRY.size(), PowerRegistry.size());
         return packCount;
      } catch (HeroPackException e) {
         this.restore();
         LOGGER.error("Loading HeroPacks FAILED!");
         throw e;
      } catch (RuntimeException e) {
         this.restore();
         LOGGER.error("Loading HeroPacks FAILED!");
         throw e;
      }
   }

   private void finalize(ReloadContainer reload) {
      synchronized (RELOAD_LOCK) {
         this.injectPackRefs(reload.packs.values());
         this.registries.forEach(t -> t.inject(reload));
         this.reloading = false;
         this.packSounds.putAll(reload.sounds);
         this.postInit.forEach(Runnable::run);
         this.postInit.clear();
         HeroPackEngine.INSTANCE.injectSounds(reload.sounds);
         System.gc();
      }
   }

   private void injectPackRefs(Collection<PackReference> collection) {
      Comparator<PackReference> c = Comparator.comparing(t -> !"fiskheroes".equals(t.domain));
      PackReference[] refs = collection.stream().sorted(c.thenComparing(Comparator.comparing(t -> t.name))).toArray(PackReference[]::new);
      List<PackReference> filter = new ArrayList<>();
      filter.add(null);
      int n = 0;

      for (PackReference ref : refs) {
         if (!this.packs.containsKey(ref.domain)) {
            if (!ref.hidden) {
               ref.pageNum = ++n;
               filter.add(ref);
            }

            this.packs.put(ref.domain, ref);
         }
      }

      this.packFilter = new PackReference.Filter(filter.toArray(new PackReference[0]));
      FiskHeroes.proxy.getMarketplaceHandler().tracker.reload();
   }

   private void reset() {
      synchronized (RELOAD_LOCK) {
         this.reloading = true;
         this.packs.reset();
         this.packSounds.reset();
         this.registries.forEach(IRestorableRegistry::reset);
         RegistryReference.refreshAll();
      }
   }

   private void restore() {
      synchronized (RELOAD_LOCK) {
         this.packs.restore();
         this.packSounds.restore();
         this.registries.forEach(IRestorableRegistry::restore);
         this.reloading = false;
      }
   }
}
