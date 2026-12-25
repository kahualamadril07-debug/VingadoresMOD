package com.fiskmods.heroes.marketplace;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/** Port fiel de MarketplaceTracker (1.7.10): rastreador de instalações — lógica original integral. */
public interface MarketplaceTracker {
   MarketplaceTracker NULL = new MarketplaceTracker() {};

   default void install(String domain) {
   }

   default void uninstall(String domain) {
   }

   default void reload() {
   }

   default Collection<String> additions() {
      return Collections.emptyList();
   }

   default Collection<String> removals() {
      return Collections.emptyList();
   }

   class ServerImpl implements MarketplaceTracker {
      public final Set<String> added = new HashSet<>();
      public final Set<String> removed = new HashSet<>();

      public ServerImpl() {
      }

      @Override
      public void install(String domain) {
         this.added.add(domain);
         this.removed.remove(domain);
      }

      @Override
      public void uninstall(String domain) {
         this.removed.add(domain);
         this.added.remove(domain);
      }

      @Override
      public void reload() {
         this.added.clear();
         this.removed.clear();
      }

      @Override
      public Collection<String> additions() {
         return this.added;
      }

      @Override
      public Collection<String> removals() {
         return this.removed;
      }
   }
}
