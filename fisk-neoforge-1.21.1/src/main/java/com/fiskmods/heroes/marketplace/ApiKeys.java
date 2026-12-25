package com.fiskmods.heroes.marketplace;

import com.fiskmods.heroes.util.connection.WebConnection;
import com.google.common.base.Preconditions;
import com.google.gson.JsonParseException;
import java.io.IOException;

/** Port fiel de ApiKeys (1.7.10): chaves de API do marketplace — lógica original integral. */
public class ApiKeys {
   private static final String KEYS_URL = "https://gist.githubusercontent.com/FiskFille/a8a7cc8714550a4f9b3ba677e918b408/raw/keys.json";
   private static ApiKeys instance;
   private String curse;

   public ApiKeys() {
   }

   public static void load() throws MarketplaceException {
      try {
         instance = WebConnection.start("https://gist.githubusercontent.com/FiskFille/a8a7cc8714550a4f9b3ba677e918b408/raw/keys.json")
            .orThrow((message, code) -> new MarketplaceException("Could not connect to API keys: " + code + " " + message))
            .readJson(RemoteMarketplace.GSON, ApiKeys.class);
      } catch (JsonParseException e) {
         throw new MarketplaceException("Could not parse API keys JSON: " + e, e);
      } catch (IOException e) {
         throw new MarketplaceException("Could not connect to API keys: " + e, e);
      }

      if (instance == null || instance.curse == null) {
         throw new MarketplaceException("Could not load API keys: null");
      }
   }

   public static String curseKey() {
      return (String)Preconditions.checkNotNull(instance.curse, "Cannot access API keys before they have been loaded");
   }
}
