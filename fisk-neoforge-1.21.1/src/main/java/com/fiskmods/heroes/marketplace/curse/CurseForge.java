package com.fiskmods.heroes.marketplace.curse;

import com.fiskmods.heroes.marketplace.ApiKeys;
import com.fiskmods.heroes.marketplace.MarketplaceException;
import com.fiskmods.heroes.marketplace.RemoteMarketplace;
import com.fiskmods.heroes.util.connection.WebConnection;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.util.function.Predicate;

/** Port fiel de CurseForge (1.7.10): API do CurseForge — lógica original integral. */
public class CurseForge {
   public CurseForge() {
   }

   public static WebConnection<?> connect(String path) throws IOException {
      return WebConnection.start("https://api.curseforge.com" + path).property("x-api-key", ApiKeys.curseKey());
   }

   public static <T> T query(Class<T> type, String path, Predicate<T> validate) throws MarketplaceException {
      try {
         WebConnection<MarketplaceException> conn = connect(path)
            .orThrow((message, code) -> new MarketplaceException("Could not connect to " + path + ": " + code + " " + message));

         try (Reader reader = conn.read()) {
            T value = (T)RemoteMarketplace.GSON.fromJson(reader, type);
            if (value != null && validate.test(value)) {
               return value;
            } else {
               throw new MarketplaceException("Could not load " + path + ": null");
            }
         }
      } catch (JsonParseException e) {
         throw new MarketplaceException("Could not parse marketplace index JSON: " + e, e);
      } catch (IOException e) {
         throw new MarketplaceException("Could not connect to marketplace index: " + e, e);
      }
   }
}
