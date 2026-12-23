package com.fiskmods.heroes.common.registry;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.Iterator;

/**
 * Reimplementacao fiel da ObjectIntIdentityMap do Minecraft 1.7.10.
 * Mesma semantica: put(obj, id), idFor(obj), byId(id), containsId(id).
 */
public class IntIdentityMap<T> implements Iterable<T> {
   private final Object2IntMap<T> identityMap = new Object2IntOpenHashMap<>();
   private final java.util.List<T> objectList = new java.util.ArrayList<>();

   public IntIdentityMap() {
      this.identityMap.defaultReturnValue(-1);
   }

   public void put(T key, int value) {
      this.identityMap.put(key, value);

      while (this.objectList.size() <= value) {
         this.objectList.add(null);
      }

      this.objectList.set(value, key);
   }

   public int getId(T key) {
      return this.identityMap.getInt(key);
   }

   public T byId(int value) {
      return value >= 0 && value < this.objectList.size() ? this.objectList.get(value) : null;
   }

   public boolean containsId(int value) {
      return this.byId(value) != null;
   }

   @Override
   public Iterator<T> iterator() {
      return this.objectList.iterator();
   }
}
