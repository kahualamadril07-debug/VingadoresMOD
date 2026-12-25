package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.marketplace.curse.schemas.CFFile;
import com.fiskmods.heroes.marketplace.curse.schemas.CFFileIndex;
import com.fiskmods.heroes.util.connection.WebConnection;
import com.fiskmods.heroes.util.function.HandledRunnable;
import com.google.common.collect.ImmutableList;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Port fiel de RemoteMarketplace (1.7.10): repositório remoto do marketplace — lógica original integral. */
public class RemoteMarketplace {
   public static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(
      2, new ThreadFactoryBuilder().setNameFormat("fiskheroes-marketplace").setDaemon(true).build()
   );
   public static final Gson GSON = new GsonBuilder().setDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").create();
   private static final String REPO_URL = "https://gist.githubusercontent.com/FiskFille/a8a7cc8714550a4f9b3ba677e918b408/raw/packs.json";
   private static RemoteMarketplace instance;
   private static Consumer<MarketplaceException> exceptionHandler;
   private List<MarketplacePack> data;
   private Map<String, String> removalReasons;

   private RemoteMarketplace() {
   }

   public static void load() throws MarketplaceException {
      try {
         instance = WebConnection.start("https://gist.githubusercontent.com/FiskFille/a8a7cc8714550a4f9b3ba677e918b408/raw/packs.json")
            .orThrow((message, code) -> new MarketplaceException("Could not connect to marketplace repository: " + code + " " + message))
            .readJson(GSON, RemoteMarketplace.class);
      } catch (JsonParseException e) {
         throw new MarketplaceException("Could not parse marketplace repository JSON: " + e, e);
      } catch (IOException e) {
         throw new MarketplaceException("Could not connect to marketplace repository: " + e, e);
      }

      if (instance == null || instance.data == null) {
         throw new MarketplaceException("Could not load marketplace repository: null");
      }
   }

   public static void init(
      Predicate<MarketplacePack> predicate, Consumer<MarketplacePack> add, HandledRunnable<Exception> finish, Consumer<MarketplaceException> error
   ) {
      EXECUTOR.submit(() -> {
         try {
            exceptionHandler = error;

            try {
               ApiKeys.load();
               load();

               for (MarketplacePack pack : instance.data) {
                  if (predicate.test(pack)) {
                     pack.query();
                     add.accept(pack);
                  }
               }
            } catch (MarketplaceException e) {
               e.printStackTrace();
               error.accept(e);
            } finally {
               finish.run();
            }
         } catch (Exception e) {
            e.printStackTrace();
            error.accept(new MarketplaceException(e.getMessage(), e));
         }
      });
   }

   public static void init(Consumer<MarketplacePack> add, HandledRunnable<Exception> finish, Consumer<MarketplaceException> error) {
      init(t -> true, add, finish, error);
   }

   public static void initAndSearch(String domain, Consumer<MarketplacePack> finish, Consumer<MarketplaceException> error) {
      AtomicReference<MarketplacePack> pack = new AtomicReference<>();
      init(t -> t.domain.equals(domain), pack::set, () -> finish.accept(pack.get()), error);
   }

   public static Collection<MarketplacePack> getCachedPacks() {
      return (Collection<MarketplacePack>)(instance != null ? ImmutableList.copyOf(instance.data) : Collections.emptyList());
   }

   public static String getRemovalReason(String domain) {
      return instance != null ? instance.removalReasons.get(domain) : null;
   }

   public static CFFile getOrQueryFile(CFFileIndex index) {
      synchronized (index) {
         if (index.getFile() != null) {
            return index.getFile();
         }

         if (!index.isLoading()) {
            EXECUTOR.submit(() -> {
               try {
                  index.query();
               } catch (MarketplaceException e) {
                  e.printStackTrace();
                  exceptionHandler.accept(e);
               }
            });
         }

         return null;
      }
   }
}
