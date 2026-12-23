package com.fiskmods.heroes.common.registry;

import java.util.Iterator;

/**
 * Port fiel do FiskRegistryNumerical (1.7.10) para 1.20.1.
 */
public class FiskRegistryNumerical<T extends FiskRegistryEntry<T>> extends FiskSimpleRegistry<T> {
   protected IntIdentityMap<T> underlyingIntegerMap = new IntIdentityMap<>();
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
      this.underlyingIntegerMap.put(value, id);
      super.putObject(key, value);
   }

   public int getIDForObject(T value) {
      return this.underlyingIntegerMap.getId(value);
   }

   public T getObjectById(int id) {
      return this.castDefault(this.underlyingIntegerMap.byId(id));
   }

   public boolean containsId(int id) {
      return this.underlyingIntegerMap.containsId(id);
   }

   @Override
   public Iterator<T> iterator() {
      return this.underlyingIntegerMap.iterator();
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
