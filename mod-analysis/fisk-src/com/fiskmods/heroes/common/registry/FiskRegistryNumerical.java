package com.fiskmods.heroes.common.registry;

import java.util.Iterator;
import net.minecraft.util.ObjectIntIdentityMap;

public class FiskRegistryNumerical<T extends FiskRegistryEntry<T>> extends FiskSimpleRegistry<T> {
   protected ObjectIntIdentityMap underlyingIntegerMap = new ObjectIntIdentityMap();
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

   @Override
   public void func_82595_a(Object key, Object value) {
      this.putObject(String.valueOf(key), (T)value);
   }

   public void addObject(int id, String key, T value) {
      this.underlyingIntegerMap.func_148746_a(value, id);
      super.putObject(key, value);
   }

   public int getIDForObject(T value) {
      return this.underlyingIntegerMap.func_148747_b(value);
   }

   public T getObjectById(int id) {
      return this.castDefault((T)this.underlyingIntegerMap.func_148745_a(id));
   }

   public boolean containsId(int id) {
      return this.underlyingIntegerMap.func_148744_b(id);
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
