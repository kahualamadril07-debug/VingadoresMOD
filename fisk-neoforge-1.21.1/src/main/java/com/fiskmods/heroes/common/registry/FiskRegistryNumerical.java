package com.fiskmods.heroes.common.registry;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Port fiel de FiskRegistryNumerical (1.7.10): registro com IDs numericos (usado por DataRegistry, Rule, ...).
 * Adaptacao de plataforma: ObjectIntIdentityMap (removido) -> lista/mapa proprios com a MESMA API.
 */
public class FiskRegistryNumerical<T extends FiskRegistryEntry<T>> extends FiskSimpleRegistry<T> {
   protected final List<T> byId = new ArrayList<>();
   protected int nextId = -1;

   public FiskRegistryNumerical(String domain, String key) {
      super(domain, key);
   }

   @Override
   public void putObject(String key, T value) {
      if (this.containsKey(key)) {
         this.addObject(this.getIDForObject(value), key, value);
      } else {
         this.addObject(++this.nextId, key, value);
      }
   }

   public void addObject(int id, String key, T value) {
      while (this.byId.size() <= id) {
         this.byId.add(null);
      }

      this.byId.set(id, value);
      super.putObject(key, value);
   }

   public int getIDForObject(T value) {
      for (int i = 0; i < this.byId.size(); i++) {
         if (this.byId.get(i) == value) {
            return i;
         }
      }

      return -1;
   }

   public T getObjectById(int id) {
      return this.castDefault(id >= 0 && id < this.byId.size() ? this.byId.get(id) : null);
   }

   public boolean containsId(int id) {
      return this.getObjectById(id) != null;
   }

   @Override
   public Iterator<T> iterator() {
      return this.byId.stream().filter(java.util.Objects::nonNull).iterator();
   }

   public T lookup(String key) {
      if (this.containsKey(key)) {
         return this.getObject(key);
      }

      try {
         int id = Integer.parseInt(key);
         if (this.containsId(id)) {
            return this.getObjectById(id);
         }
      } catch (NumberFormatException var3) {
      }

      return null;
   }
}
